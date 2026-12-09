package io.github.kotplat.reusebench.core

data class Card(
    val id: String,
    val bank: String,
    val last4: String,
    val balanceCents: Long,
)
