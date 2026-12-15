package com.unfinished.preview

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.unfinished.app.data.*
import com.unfinished.app.data.media.LocalMediaStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class IntegrationTest {
    @get:Rule val compose = createAndroidComposeRule<PreviewActivity>()

    @Test fun noteDraftSealAndRead() {
        val unique = "Test${System.currentTimeMillis()}"
        compose.onNodeWithText("留下一段").performClick()
        compose.waitUntil(15000) { compose.onAllNodes(hasContentDescription("标题（可不填）") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("标题（可不填）").performTextClearance()
        compose.onNodeWithContentDescription("笔记正文").performTextClearance()
        compose.onNodeWithContentDescription("标题（可不填）").performTextInput(unique)
        compose.onNodeWithContentDescription("笔记正文").performTextInput("A quiet test memory")
        compose.onNodeWithText("完成").performClick()
        compose.onNodeWithText("存草稿").performClick()
        compose.waitUntil(15000) { compose.onAllNodesWithText("草稿已保存。").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("知道了").performClick()
        compose.runOnUiThread { compose.activity.recreate() }
        compose.waitUntil(15000) { compose.onAllNodesWithText("留下一段").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("留下一段").performClick()
        compose.waitUntil(15000) { compose.onAllNodesWithText(unique).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("去封存").performClick()
        try { compose.waitUntil(15000) { compose.onAllNodesWithText("静静保存",useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty() } }
        catch(e:Throwable){throw AssertionError("封存页未出现：\n"+compose.onRoot(useUnmergedTree=true).printToString(),e)}
        compose.onNodeWithText("静静保存",useUnmergedTree=true).performScrollTo().performClick()
        compose.onNodeWithText("确认封存").performClick()
        compose.waitUntil(15000) { compose.onAllNodesWithText("已经收好").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("回到今天").performClick()
        compose.onNodeWithText("过去").performClick()
        compose.waitUntil(15000) { compose.onAllNodesWithText(unique).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText(unique).performClick()
        compose.waitUntil(15000) { compose.onAllNodesWithText("A quiet test memory").fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun themePaletteAndAppearanceOptionsDoNotCrash() {
        compose.onNodeWithContentDescription("设置").performClick()
        compose.onNodeWithText("外观与阅读").performClick()
        compose.onNodeWithText("纸间紫", useUnmergedTree=true).performClick()
        compose.onNodeWithText("跟随系统", useUnmergedTree=true).assertExists().performClick()
        compose.onNodeWithText("深色", useUnmergedTree=true).performClick()
        compose.onNodeWithText("纸间紫", useUnmergedTree=true).assertExists()
        compose.onNodeWithText("跟随系统", useUnmergedTree=true).performClick()
    }

    @Test fun encryptedPhotoDraftSurvivesSeal() = runBlocking {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val id=UUID.randomUUID().toString()
        val database=Room.inMemoryDatabaseBuilder(context,UnfinishedDatabase::class.java).build()
        val repository=MemoryRepository(database,LocalCipher("unfinished.test.$id"),"test-$id")
        val root=File(context.cacheDir,"media-$id")
        val media=LocalMediaStore(context,"test-$id",rootDirectory=root,keyAlias="unfinished.test.media.$id")
        val gateway=LocalCaptureGateway(context,repository,media)
        val image=File(context.cacheDir,"$id.png")
        try {
            image.outputStream().use { Bitmap.createBitmap(32,32,Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG,100,it) }
            var draft=gateway.saveDraft(CaptureDraft(text="kept",policy="QUIET"))
            val photo=gateway.importPhoto(draft.id,Uri.fromFile(image))
            val second=gateway.importPhoto(draft.id,Uri.fromFile(image))
            draft=checkNotNull(gateway.loadDraft(draft.id))
            assertFalse(photo.cueAllowed)
            draft=gateway.saveDraft(draft.copy(photos=listOf(draft.photos.last().copy(cueAllowed=true),draft.photos.first())))
            val restored=checkNotNull(gateway.loadDraft(draft.id))
            assertEquals(listOf(second.id,photo.id),restored.photos.map{it.id})
            assertTrue(restored.photos.first().cueAllowed)
            assertFalse(restored.photos.last().cueAllowed)
            gateway.seal(draft)
            assertTrue(checkNotNull(gateway.loadDraft(draft.id)).sealed)
            assertEquals("kept",repository.readOriginal(draft.id))
            assertNotNull(gateway.preview(draft.photos.first()))
        } finally { repository.closeObservations();database.close();image.delete();root.deleteRecursively() }
    }

    @Test fun encounterExposureAndCompletion() = runBlocking {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val id=UUID.randomUUID().toString()
        val db=Room.inMemoryDatabaseBuilder(context,UnfinishedDatabase::class.java).build()
        val repository=MemoryRepository(db,LocalCipher("unfinished.test.$id"),"test-$id")
        try {
            val draft=CaptureDraft(text="original",place="Blue Pier",people="Alex",occurredDate="summer",policy="FIXED_DATE",fixedDate=System.currentTimeMillis()-1000,cues=listOf(CaptureCue(value="sea")))
            repository.sealCaptureDraft(draft)
            assertTrue(repository.matchesCaptureContext(draft.id,"pier"))
            assertTrue(repository.matchesCaptureContext(draft.id,"summer"))
            assertFalse(repository.matchesCaptureContext(draft.id,"original"))
            repository.setRandomEnabled(false)
            val encounter=checkNotNull(repository.schedule().encounter)
            assertEquals(draft.id,encounter.memory.id)
            assertTrue(db.memoryDao().memoryExposures(draft.id).isEmpty())
            repository.shoreVisible(encounter.event.id)
            val cue=checkNotNull(repository.nextCue(encounter.session.id))
            repository.cueVisible(encounter.session.id,cue.id)
            val afterCue=checkNotNull(db.memoryDao().findMemory(draft.id))
            assertTrue(checkNotNull(afterCue.cooldownUntil)>=System.currentTimeMillis()+6*V1Rules.DAY_MS)
            repository.stopRecall(encounter.session.id)
            assertNull(repository.nextCue(encounter.session.id))
            val request=repository.requestReveal(encounter.session.id)
            assertEquals("original",repository.readOriginal(draft.id))
            assertTrue(db.memoryDao().memoryExposures(draft.id).none { it.kind=="ORIGINAL" })
            repository.originalVisible(request)
            val afterOriginal=checkNotNull(db.memoryDao().findMemory(draft.id))
            assertTrue(checkNotNull(afterOriginal.cooldownUntil)>=System.currentTimeMillis()+29*V1Rules.DAY_MS)
            repository.complete(encounter.session.id,"later")
            assertEquals("later",repository.recallHistoryDetails(draft.id).single().reflections.single())
        } finally {repository.closeObservations();db.close()}
    }

    @Test fun existingLocalLockProtectsStartup() {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val lock=AppLockStore(context)
        try {
            lock.setPin("4826")
            compose.runOnUiThread { compose.activity.recreate() }
            compose.waitUntil(15000) { compose.onAllNodesWithText("解锁未完成").fetchSemanticsNodes().isNotEmpty() }
            compose.onNode(hasSetTextAction()).performTextInput("4826")
            compose.onNodeWithText("解锁").performClick()
            compose.waitUntil(15000) { compose.onAllNodesWithText("留下一段").fetchSemanticsNodes().isNotEmpty() }
        } finally { lock.disable() }
    }

    @Test fun encounterScreenRecordsVisibleContent() {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val repository=MemoryRepository(context)
        val unique="Memory${System.currentTimeMillis()}"
        val draft=CaptureDraft(title=unique,text="visible original",policy="FIXED_DATE",fixedDate=System.currentTimeMillis()-1000,cues=listOf(CaptureCue(value="quiet cue")))
        try {
            runBlocking { repository.sealCaptureDraft(draft); repository.schedule() }
            compose.waitUntil(20000) { compose.onAllNodesWithText("先回忆一下").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("先回忆一下").performClick()
            compose.waitUntil(15000) { compose.onAllNodesWithText("给一点线索").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("给一点线索").performClick()
            compose.waitUntil(15000) { compose.onAllNodesWithText("quiet cue").fetchSemanticsNodes().isNotEmpty() }
            compose.waitUntil(15000) { runBlocking { repository.database.memoryDao().memoryExposures(draft.id).any{it.kind=="CUE"} } }
            compose.onNodeWithText("直接打开原记录").performClick()
            compose.waitUntil(15000) { compose.onAllNodesWithText("visible original").fetchSemanticsNodes().isNotEmpty() }
            compose.waitUntil(15000) { runBlocking { repository.database.memoryDao().memoryExposures(draft.id).any{it.kind=="ORIGINAL"} } }
            compose.waitUntil(15000) { compose.onAllNodes(hasText("写下此刻的回应") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("写下此刻的回应").performClick()
            compose.onNodeWithText("这次先不写").performClick()
            compose.waitUntil(15000) { compose.onAllNodesWithText("相遇完成").fetchSemanticsNodes().isNotEmpty() }
        } finally {runBlocking { repository.delete(draft.id) };repository.closeObservations()}
    }
}
