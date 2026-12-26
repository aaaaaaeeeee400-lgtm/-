package com.mahami.app

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private val onToggleDone: (TaskItem) -> Unit,
    private val onDelete: (TaskItem) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private var items: List<TaskItem> = emptyList()

    fun submitList(newItems: List<TaskItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cbDone: CheckBox = itemView.findViewById(R.id.cbDone)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTaskTitle)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)

        fun bind(task: TaskItem) {
            cbDone.setOnCheckedChangeListener(null)
            cbDone.isChecked = task.isDone
            tvTitle.text = task.title

            if (task.isDone) {
                tvTitle.paintFlags = tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                tvTitle.setTextColor(ContextCompat.getColor(itemView.context, R.color.text_done))
            } else {
                tvTitle.paintFlags = tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                tvTitle.setTextColor(ContextCompat.getColor(itemView.context, R.color.text_primary))
            }

            cbDone.setOnCheckedChangeListener { _, _ ->
                onToggleDone(task)
            }

            itemView.setOnClickListener {
                onToggleDone(task)
            }

            btnDelete.setOnClickListener {
                onDelete(task)
            }
        }
    }
}
