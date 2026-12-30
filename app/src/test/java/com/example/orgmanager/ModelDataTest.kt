package com.example.orgmanager

import com.example.orgmanager.modeldata.Announcement
import com.example.orgmanager.modeldata.Divisi
import com.example.orgmanager.modeldata.Event
import com.example.orgmanager.modeldata.FormKegiatanUiState
import com.example.orgmanager.modeldata.KegiatanForm
import com.example.orgmanager.modeldata.OrgDataRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelDataTest {
    @Test
    fun orgDataRepository_containsInitialDivisionsAndSeededEntities() {
        assertTrue(OrgDataRepository.divisions.size >= 6)
        assertTrue(OrgDataRepository.users.isNotEmpty())
        assertTrue(OrgDataRepository.events.isNotEmpty())
        assertTrue(OrgDataRepository.announcements.isNotEmpty())
        assertTrue(OrgDataRepository.notulensiList.isNotEmpty())
        assertTrue(OrgDataRepository.iuranKasList.isNotEmpty())
    }

    @Test
    fun eventAndAnnouncement_haveExpectedDefaultSrsFields() {
        val event = Event(id = "1", title = "Rapat", date = "30 Des 2026", location = "Ruang BPH")
        assertEquals("Direncanakan", event.status)

        val ann = Announcement(id = "1", title = "Info", content = "Isi", date = "30 Des 2026")
        assertEquals("Umum", ann.kategori)
        assertEquals("Info", ann.prioritas)

        val div = Divisi(id = "1", namaDivisi = "Kominfo")
        assertEquals(20, div.kuota)
    }

    @Test
    fun formKegiatanUiState_defaultsToInvalidAndIdle() {
        val state = FormKegiatanUiState()
        assertFalse(state.isEntryValid)
        assertFalse(state.isSubmitting)
        assertEquals("Direncanakan", KegiatanForm().status)
    }
}
