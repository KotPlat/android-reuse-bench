package io.github.kotplat.reusebench.views.c.reuse

import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.viewbinding.ViewBinding
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

/** `private val binding by viewBinding(ActivityHomeBinding::inflate)` */
fun <VB : ViewBinding> AppCompatActivity.viewBinding(inflate: (LayoutInflater) -> VB): Lazy<VB> =
    lazy(LazyThreadSafetyMode.NONE) { inflate(layoutInflater) }

/**
 * `private val binding by viewBinding(FragmentCardPickerBinding::bind)`
 * Binds the Fragment's view on first use and drops it when the view is
 * destroyed, so the Fragment never holds a dead view.
 */
fun <VB : ViewBinding> Fragment.viewBinding(bind: (View) -> VB): ReadOnlyProperty<Fragment, VB> =
    FragmentViewBinding(this, bind)

private class FragmentViewBinding<VB : ViewBinding>(
    fragment: Fragment,
    private val bind: (View) -> VB,
) : ReadOnlyProperty<Fragment, VB> {

    private var binding: VB? = null

    init {
        fragment.lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onCreate(owner: LifecycleOwner) {
                fragment.viewLifecycleOwnerLiveData.observe(fragment) { viewOwner ->
                    viewOwner?.lifecycle?.addObserver(object : DefaultLifecycleObserver {
                        override fun onDestroy(owner: LifecycleOwner) {
                            binding = null
                        }
                    })
                }
            }
        })
    }

    override fun getValue(thisRef: Fragment, property: KProperty<*>): VB =
        binding ?: bind(thisRef.requireView()).also { binding = it }
}
