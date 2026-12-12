package escape

/** Stable IDs for the V1.2 palette catalog. */
object ThemeRules {
    val prices = listOf(0, 0, 0, 0, 300, 500, 750)
    val free = prices.indices.filter { prices[it] == 0 }.toSet()
    fun migrate(old: Set<Int>): Set<Int> = free + old.mapNotNull { mapOf(2 to 6, 3 to 6, 4 to 5, 5 to 4)[it] }
    data class Selection(val coins: Int, val owned: Set<Int>, val selected: Int)
    fun select(id: Int, coins: Int, owned: Set<Int>): Selection? {
        val price = prices.getOrNull(id) ?: return null
        val cost = if (id in owned) 0 else price
        if (coins < cost) return null
        return Selection(coins - cost, owned + id, id)
    }
    fun dailyGiftAvailable(today: String, previous: String?) = previous == null || today > previous
}
