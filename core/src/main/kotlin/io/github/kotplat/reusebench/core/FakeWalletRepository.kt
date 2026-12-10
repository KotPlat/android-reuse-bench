package io.github.kotplat.reusebench.core

import kotlinx.coroutines.delay

/**
 * In-memory data with a fixed delay, so every screen has a real loading state.
 * Set [failNext] to make the next call throw, so every screen has a real error.
 */
class FakeWalletRepository(
    private val delayMillis: Long = 600,
) : WalletRepository {

    @Volatile var failNext: Boolean = false

    private val cards = mutableListOf(
        Card("c1", "National Bank", "4821", 1_250_000),
        Card("c2", "City Bank", "0917", 84_300),
        Card("c3", "Post Office", "3305", 5_000),
    )

    private val receipts = mutableListOf(
        Receipt("r1", "01012345678", 25_000),
        Receipt("r2", "01198765432", 4_050),
    )

    override suspend fun cards(): List<Card> = call { cards.toList() }

    override suspend fun receipts(): List<Receipt> = call { receipts.toList() }

    override suspend fun card(id: String): Card =
        call { cards.first { it.id == id } }

    override suspend fun transfer(fromCardId: String, toPhone: String, amountCents: Long) = call {
        val index = cards.indexOfFirst { it.id == fromCardId }
        val from = cards[index]
        check(from.balanceCents >= amountCents) { "Not enough balance" }
        cards[index] = from.copy(balanceCents = from.balanceCents - amountCents)
        receipts += Receipt("r${receipts.size + 1}", toPhone, amountCents)
    }

    private suspend fun <T> call(block: () -> T): T {
        delay(delayMillis)
        if (failNext) {
            failNext = false
            error("Something went wrong. Try again.")
        }
        return block()
    }
}
