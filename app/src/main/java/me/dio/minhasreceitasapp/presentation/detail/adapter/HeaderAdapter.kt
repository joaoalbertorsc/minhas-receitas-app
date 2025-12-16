package me.dio.minhasreceitasapp.presentation.detail.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import me.dio.minhasreceitasapp.databinding.ItemHeaderBinding

class HeaderAdapter(private val title: String, private val onAddClick: () -> Unit) :
    RecyclerView.Adapter<HeaderAdapter.HeaderViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HeaderViewHolder {
        val binding = ItemHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HeaderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HeaderViewHolder, position: Int) {
        holder.bind(title, onAddClick)
    }

    override fun getItemCount() = 1

    class HeaderViewHolder(private val binding: ItemHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(title: String, onAddClick: () -> Unit) {
            binding.tvHeaderTitle.text = title
            binding.btnAdd.setOnClickListener {
                onAddClick()
            }
        }
    }
}