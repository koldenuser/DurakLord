package com.abusegpt.duraklord

object Deck {
    enum class Suit(val sym: String) { S("♠"), H("♥"), D("♦"), C("♣") }
    val ranks = listOf("6","7","8","9","10","J","Q","K","A")

    data class Card(val rank: String, val suit: Suit) {
        override fun toString() = "$rank${suit.sym}"
    }

    val all: List<Card> = ranks.flatMap { r -> Suit.values().map { Card(r, it) } }

    private val played = HashSet<String>()

    fun key(c: Card) = c.rank + c.suit.name
    fun play(c: Card) { played.add(key(c)) }
    fun unplay(c: Card) { played.remove(key(c)) }
    fun reset() = played.clear()

    fun remaining(): List<Card> = all.filter { key(it) !in played }
    fun playedCount() = played.size
    fun remainingCount() = all.size - played.size

    fun remainingTrumps(trump: Suit): Int =
        remaining().count { it.suit == trump }
}
