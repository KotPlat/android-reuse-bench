package io.github.kotplat.reusebench.core

interface WalletRepository {
    suspend fun cards(): List<Card>
    suspend fun card(id: String): Card
    suspend fun receipts(): List<Receipt>
    suspend fun transfer(fromCardId: String, toPhone: String, amountCents: Long)
}
