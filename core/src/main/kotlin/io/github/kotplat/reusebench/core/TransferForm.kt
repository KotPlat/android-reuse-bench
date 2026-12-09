package io.github.kotplat.reusebench.core

enum class TransferError { InvalidPhone, InvalidAmount }

/** Egyptian mobile numbers: 11 digits starting with 010, 011, 012 or 015. */
fun validateTransfer(phone: String, amount: String): TransferError? = when {
    !Regex("""^01[0125]\d{8}$""").matches(phone.trim()) -> TransferError.InvalidPhone
    parseMoney(amount) == null -> TransferError.InvalidAmount
    else -> null
}
