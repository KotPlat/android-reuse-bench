package io.github.kotplat.reusebench.compose.a.reuse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.kotplat.reusebench.core.Analytics
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Every screen state has loading and an error the template knows how to show. */
interface ScreenState {
    val isLoading: Boolean
    val errorMessage: String?
}

/**
 * Template for every ViewModel: state, one-off effects, loading/error
 * handling and "screen opened" analytics. Subclasses fill in [withStatus].
 */
abstract class BaseViewModel<S : ScreenState, E>(
    initialState: S,
    private val analytics: Analytics? = null,
    private val analyticsName: String? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState)
    val uiState: StateFlow<S> = _uiState.asStateFlow()

    private val _effects = Channel<E>(Channel.BUFFERED)
    val effects: Flow<E> = _effects.receiveAsFlow()

    init {
        // A ViewModel outlives rotation, so this logs once per screen.
        if (analytics != null && analyticsName != null) analytics.screenOpened(analyticsName)
    }

    protected val state: S get() = _uiState.value

    /** Required: copy the state with new loading and error values. */
    protected abstract fun S.withStatus(isLoading: Boolean, errorMessage: String?): S

    protected fun setState(reduce: S.() -> S) = _uiState.update(reduce)

    protected fun sendEffect(effect: E) {
        viewModelScope.launch { _effects.send(effect) }
    }

    /** Runs [block] with loading on, and turns a failure into the screen's error. */
    protected fun launchLoading(block: suspend () -> Unit): Job = viewModelScope.launch {
        setState { withStatus(isLoading = true, errorMessage = null) }
        try {
            block()
            setState { withStatus(isLoading = false, errorMessage = null) }
        } catch (e: CancellationException) {
            throw e // never swallow cancellation
        } catch (e: Exception) {
            setState { withStatus(isLoading = false, errorMessage = e.message) }
        }
    }

    private var readyLogged = false

    /** AppScreen calls this on every state that is not loading; logs "screen ready" once per screen. */
    fun onNotLoading() {
        if (readyLogged) return
        readyLogged = true
        if (analytics != null && analyticsName != null) analytics.screenReady(analyticsName)
    }

    /** The UI calls this once it has shown the error, so it is not shown again. */
    fun errorShown() = setState { withStatus(isLoading, errorMessage = null) }
}
