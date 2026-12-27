package com.example

import com.example.games.TournamentCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TournamentCatalogTest {

    @Test
    fun generateLiveEvents_producesFourDistinctNonRepeatingGames() {
        val now = System.currentTimeMillis()
        val events = TournamentCatalog.generateLiveEvents(now)
        assertEquals(4, events.size)

        val ids = events.map { it.id }.toSet()
        assertEquals("Each tournament must have a unique ID", 4, ids.size)

        val gameNumbers = events.map { it.game.number }.toSet()
        assertEquals("Live tournaments should never duplicate the same game", 4, gameNumbers.size)

        val idRegex = Regex("^[a-zA-Z0-9_\\-]+$")
        events.forEach { ev ->
            assertTrue("Invalid Firestore ID: ${ev.id}", idRegex.matches(ev.id))
            assertTrue("Event end time must be in the future", ev.endsAtEpochMs > now)
            assertTrue("Stage must be in 1..100", ev.stageNumber in 1..100)
        }
    }

    @Test
    fun roomCodes_areDeterministicAndNormalized() {
        assertNull(TournamentCatalog.eventForRoomCode("AB"))
        val a = TournamentCatalog.eventForRoomCode("w7 k9-p2")
        val b = TournamentCatalog.eventForRoomCode("W7K9P2")
        assertNotNull(a)
        assertNotNull(b)
        assertEquals(a!!.id, b!!.id)
        assertEquals(a.game.number, b.game.number)
        assertEquals(a.stageNumber, b.stageNumber)
    }
}
