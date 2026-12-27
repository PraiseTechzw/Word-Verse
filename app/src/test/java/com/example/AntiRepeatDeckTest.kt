package com.example

import com.example.games.AntiRepeatDeck
import com.example.games.WordBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AntiRepeatDeckTest {

    @Test
    fun wordle5DeckHasZeroDuplicatesAcrossFullCycle() {
        val pool = WordBank.wordle5Words
        val seen = (0 until pool.size).map { idx ->
            AntiRepeatDeck.pick(pool, index = idx, deckSalt = 503)
        }
        assertEquals("Every word should appear once in a full cycle", pool.size, seen.distinct().size)
    }

    @Test
    fun deckNeverRepeatsBackToBackAcrossCycleBoundary() {
        val pool = listOf("ALPHA", "BRAVO", "CHARLIE", "DELTA", "ECHO")
        var prev = AntiRepeatDeck.pick(pool, index = 0, deckSalt = 42)
        for (i in 1 until 100) {
            val current = AntiRepeatDeck.pick(pool, index = i, deckSalt = 42)
            assertNotEquals("Consecutive stage $i repeated word $current", prev, current)
            prev = current
        }
    }

    @Test
    fun pickBatchReturnsUniqueItemsAndCoversPool() {
        val pool = WordBank.missingWords
        val firstBatch = AntiRepeatDeck.pickBatch(pool, startIndex = 0, count = 5, deckSalt = 419)
        val secondBatch = AntiRepeatDeck.pickBatch(pool, startIndex = 5, count = 5, deckSalt = 419)
        assertEquals(5, firstBatch.distinct().size)
        assertEquals(5, secondBatch.distinct().size)
        assertTrue(
            "Adjacent batches must not share duplicate words",
            firstBatch.intersect(secondBatch.toSet()).isEmpty()
        )
    }
}
