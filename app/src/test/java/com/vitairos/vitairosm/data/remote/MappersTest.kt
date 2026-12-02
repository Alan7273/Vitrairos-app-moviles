package com.vitairos.vitairosm.data.remote

import com.vitairos.vitairosm.TestData
import org.junit.Assert.*
import org.junit.Test

class MappersTest {
    @Test fun checkin_ida_y_vuelta() {
        val dto = TestData.checkIn(remoteId = 9).aDto("ana@mail.cl")
        assertEquals(9L, dto.id)
        assertEquals("ana@mail.cl", dto.usuarioEmail)
        val entity = dto.aEntity(1L)
        assertTrue(entity.sincronizado)
        assertEquals(9L, entity.remoteId)
        assertEquals(3, entity.animo)
    }
    @Test fun cita_ida_y_vuelta() {
        val dto = TestData.cita(remoteId = 4).aDto("ana@mail.cl")
        assertEquals(4L, dto.id)
        val entity = dto.aEntity(1L)
        assertTrue(entity.sincronizado)
        assertEquals(4L, entity.remoteId)
        assertEquals(2L, entity.profesionalId)
    }
}
