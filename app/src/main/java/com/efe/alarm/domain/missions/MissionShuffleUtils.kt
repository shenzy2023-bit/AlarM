package com.efe.alarm.domain.missions

import kotlin.random.Random

/**
 * Shuffles [items] using [random], retrying up to 10 times to produce an order different from
 * [items] and falling back to a 1-element left rotation when at least two distinct items exist.
 */
internal fun <T> shuffleDifferent(
    items: List<T>,
    random: Random = Random.Default
): List<T> {
    if (items.distinct().size < 2) return items
    var candidate = items.shuffled(random)
    var attempts = 0
    while (candidate == items && attempts < 10) {
        candidate = items.shuffled(random)
        attempts++
    }
    // Deterministic fallback rotation guarantees shuffled order != original when distinct >= 2.
    if (candidate == items) {
        candidate = items.drop(1) + items.first()
    }
    return candidate
}
