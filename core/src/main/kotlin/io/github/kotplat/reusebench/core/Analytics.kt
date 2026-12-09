package io.github.kotplat.reusebench.core

interface Analytics {
    fun screenOpened(screen: String)
}

/** Keeps events in memory so tests can check exactly what was logged. */
class RecordingAnalytics : Analytics {
    private val _events = mutableListOf<String>()
    val events: List<String> get() = synchronized(_events) { _events.toList() }

    override fun screenOpened(screen: String) {
        synchronized(_events) { _events += "opened:$screen" }
    }
}
