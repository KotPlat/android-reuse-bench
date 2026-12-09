package io.github.kotplat.reusebench.views.common

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import io.github.kotplat.reusebench.core.Card
import io.github.kotplat.reusebench.core.formatMoney
import io.github.kotplat.reusebench.views.common.databinding.ItemCardBinding

class CardAdapter(
    private val onClick: (Card) -> Unit,
) : ListAdapter<Card, CardAdapter.Holder>(Diff) {

    @SuppressLint("NotifyDataSetChanged")
    var selectedId: String? = null
        set(value) { field = value; notifyDataSetChanged() }

    class Holder(val binding: ItemCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemCardBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val card = getItem(position)
        holder.binding.bank.text = card.bank
        holder.binding.last4.text = "•••• ${card.last4}"
        holder.binding.balance.text = formatMoney(card.balanceCents)
        holder.binding.root.isChecked = card.id == selectedId
        holder.binding.root.setOnClickListener { onClick(card) }
    }

    private object Diff : DiffUtil.ItemCallback<Card>() {
        override fun areItemsTheSame(old: Card, new: Card) = old.id == new.id
        override fun areContentsTheSame(old: Card, new: Card) = old == new
    }
}
