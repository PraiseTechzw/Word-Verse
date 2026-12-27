package com.example.games

import kotlin.random.Random

/**
 * Guarantees zero back-to-back repetitions and full-pool coverage before cycling.
 * Uses seeded Fisher-Yates permutations per cycle so every stage serves a distinct item,
 * and retrying a stage cleanly advances to a fresh unique puzzle.
 */
object AntiRepeatDeck {

    /**
     * Picks an item from [pool] for a given [index] (e.g. stageNumber - 1 + retryOffset)
     * using a deterministic per-game/per-cycle shuffle.
     *
     * Guarantees:
     * 1. Within every cycle of size `pool.size`, every single item appears exactly once (0 duplicates).
     * 2. Across cycle boundaries, the first item of cycle `c+1` never equals the last item of cycle `c`.
     */
    fun <T> pick(pool: List<T>, index: Int, deckSalt: Int): T {
        require(pool.isNotEmpty()) { "Pool cannot be empty" }
        val clean = pool.distinct()
        if (clean.size == 1) return clean.first()

        val safeIndex = index.coerceAtLeast(0)
        val size = clean.size
        val cycle = safeIndex / size
        val posInCycle = safeIndex % size

        val cycleList = clean.toMutableList()
        cycleList.shuffle(Random(deckSalt * 9973 + cycle * 3571 + 17))

        if (cycle > 0) {
            val prevCycleList = clean.toMutableList()
            prevCycleList.shuffle(Random(deckSalt * 9973 + (cycle - 1) * 3571 + 17))
            val lastOfPrev = prevCycleList.last()
            if (cycleList.first() == lastOfPrev) {
                val swapIdx = (1 until size).firstOrNull { cycleList[it] != lastOfPrev } ?: 1
                val tmp = cycleList[0]
                cycleList[0] = cycleList[swapIdx]
                cycleList[swapIdx] = tmp
            }
        }
        return cycleList[posInCycle]
    }

    /**
     * Selects a contiguous slice of [count] unique items for multi-question rounds (e.g. Quiz, Match)
     * starting from a non-repeating deck cursor so adjacent stages do not show the same questions.
     */
    fun <T> pickBatch(pool: List<T>, startIndex: Int, count: Int, deckSalt: Int): List<T> {
        if (pool.isEmpty() || count <= 0) return emptyList()
        val clean = pool.distinct()
        val takeCount = count.coerceAtMost(clean.size)
        val result = ArrayList<T>(takeCount)
        val seen = HashSet<T>(takeCount)
        var cursor = startIndex.coerceAtLeast(0)
        var guard = 0
        while (result.size < takeCount && guard < clean.size * 3) {
            val candidate = pick(clean, cursor, deckSalt)
            if (seen.add(candidate)) {
                result.add(candidate)
            }
            cursor++
            guard++
        }
        return result
    }
}
