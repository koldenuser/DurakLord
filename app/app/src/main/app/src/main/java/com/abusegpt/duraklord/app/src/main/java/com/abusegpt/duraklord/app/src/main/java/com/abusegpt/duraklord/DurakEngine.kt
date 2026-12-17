package com.abusegpt.duraklord

object DurakEngine {

    enum class Suit(val sym: String) { S("♠"), H("♥"), D("♦"), C("♣") }
    val RANKS = listOf("6","7","8","9","10","J","Q","K","A")
    fun rv(r: String) = RANKS.indexOf(r)

    data class Card(val rank: String, val suit: Suit) {
        val v get() = rv(rank)
        override fun toString() = rank + suit.sym
    }

    enum class Phase { ATTACK, DEFEND, ADD, DONE }

    data class TableSlot(val attack: Card, val defense: Card?)

    data class State(
        val hand: List<Card>,
        val table: List<TableSlot>,
        val trump: Suit,
        val deckCount: Int,
        val oppCount: Int,
        val phase: Phase,
        val iAmAttacker: Boolean
    )

    fun beats(atk: Card, def: Card, trump: Suit): Boolean =
        if (def.suit == atk.suit) def.v > atk.v
        else def.suit == trump && atk.suit != trump

    fun chooseDefense(s: State): Card? {
        val idx = s.table.indexOfFirst { it.defense == null }
        if (idx < 0) return null
        val attack = s.table[idx].attack
        val candidates = s.hand.filter { beats(attack, it, s.trump) }
        if (candidates.isEmpty()) return null

        val nonTrump = candidates.filter { it.suit != s.trump }.sortedBy { it.v }
        if (nonTrump.isNotEmpty()) return nonTrump.first()

        val trumps = s.hand.filter { it.suit == s.trump }.sortedBy { it.v }
        val beatTrump = trumps.first()
        val trumpsLeft = trumps.size - 1

        if (trumpsLeft == 0 && s.deckCount > 0 && attack.v <= 3) return null
        return beatTrump
    }

    fun chooseAttack(s: State): Card? {
        if (s.table.isEmpty()) {
            val nonTrump = s.hand.filter { it.suit != s.trump }.sortedBy { it.v }
            return nonTrump.firstOrNull() ?: s.hand.sortedBy { it.v }.firstOrNull()
        }
        val tableRanks = s.table.flatMap {
            listOf(it.attack.rank) + (it.defense?.rank?.let { d -> listOf(d) } ?: emptyList())
        }.toSet()

        val addable = s.hand.filter { it.rank in tableRanks }
        if (addable.isEmpty()) return null

        val nonTrump = addable.filter { it.suit != s.trump }.sortedBy { it.v }
        if (nonTrump.isNotEmpty()) {
            val group = nonTrump.groupBy { it.rank }.minByOrNull { it.value.first().v }!!
            return group.value.first()
        }
        return addable.sortedBy { it.v }.firstOrNull()
    }

    data class Advice(val card: Card?, val text: String)

    fun advise(s: State): Advice = when (s.phase) {
        Phase.DEFEND -> chooseDefense(s)?.let { Advice(it, "Бей $it") }
            ?: Advice(null, "Бери — отбиваться дорого")
        Phase.ATTACK -> chooseAttack(s)?.let { Advice(it, "Кидай $it") }
            ?: Advice(null, "Бито")
        Phase.ADD -> chooseAttack(s)?.let { Advice(it, "Добавь $it") }
            ?: Advice(null, "Бито")
        Phase.DONE -> Advice(null, "Ход завершён")
    }
}
