package io.github.kotplat.reusebench.views.c.reuse

import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.viewbinding.ViewBinding
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

/** `private val binding by viewBinding(ActivityHomeBinding::inflate)` */
fun <VB : ViewBinding> AppCompatActivity.viewBinding(inflate: (LayoutInflater) -> VB): Lazy<VB> =
    lazy(LazyThreadSafetyMode.NONE) { inflate(layoutInflater) }

/**
 * `private val binding by viewBinding(FragmentCardPickerBinding::bind)`
 * Binds the Fragment's view on first use and drops it when that view's
 * lifecycle ends, so the Fragment never holds a dead view.
 */
fun <VB : ViewBinding> Fragment.viewBinding(bind: (View) -> VB): ReadOnlyProperty<Fragment, VB> =
    FragmentViewBinding(bind)

private class FragmentViewBinding<VB : ViewBinding>(
    private val bind: (View) -> VB,
) : ReadOnlyProperty<Fragment, VB> {

    private var binding: VB? = null

    override fun getValue(thisRef: Fragment, property: KProperty<*>): VB {
        binding?.let { return it }
        val viewLifecycle = thisRef.viewLifecycleOwner.lifecycle
        // The view lifecycle reaches DESTROYED before Fragment.onDestroyView
        // runs, so binding again there would leak a dead view: fail instead.
        check(viewLifecycle.currentState != Lifecycle.State.DESTROYED) {
            "Binding used after the Fragment's view was destroyed"
        }
        viewLifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                binding = null
            }
        })
        return bind(thisRef.requireView()).also { binding = it }
    }
}
