package io.github.kotplat.reusebench.core

fun formatMoney(cents: Long): String {
    val whole = cents / 100
    val fraction = (cents % 100).toString().padStart(2, '0')
    return "EGP " + whole.toString().reversed().chunked(3).joinToString(",").reversed() + ".$fraction"
}

/** "12.50" -> 1250. Returns null for anything that is not a positive amount. */
fun parseMoney(text: String): Long? {
    val match = Regex("""^(\d{1,9})(?:\.(\d{1,2}))?$""").matchEntire(text.trim()) ?: return null
    val whole = match.groupValues[1].toLong()
    val fraction = match.groupValues[2].padEnd(2, '0').ifEmpty { "00" }.toLong()
    return (whole * 100 + fraction).takeIf { it > 0 }
}
