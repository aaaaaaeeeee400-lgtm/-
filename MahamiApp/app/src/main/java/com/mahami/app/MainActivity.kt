package com.mahami.app

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.ChipGroup
import com.google.android.material.progressindicator.LinearProgressIndicator

class MainActivity : AppCompatActivity() {

    private enum class FilterMode {
        ALL, ACTIVE, DONE
    }

    private lateinit var storage: TaskStorage
    private lateinit var adapter: TaskAdapter
    private lateinit var tasks: MutableList<TaskItem>

    private lateinit var etTaskInput: EditText
    private lateinit var btnAddTask: MaterialButton
    private lateinit var chipGroupFilter: ChipGroup
    private lateinit var btnClearDone: TextView
    private lateinit var tvProgress: TextView
    private lateinit var progressTasks: LinearProgressIndicator
    private lateinit var rvTasks: RecyclerView
    private lateinit var layoutEmpty: View

    private var currentFilter = FilterMode.ALL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        storage = TaskStorage(this)
        tasks = storage.loadTasks()

        bindViews()
        setupRecyclerView()
        setupListeners()
        refreshUi()
    }

    private fun bindViews() {
        etTaskInput = findViewById(R.id.etTaskInput)
        btnAddTask = findViewById(R.id.btnAddTask)
        chipGroupFilter = findViewById(R.id.chipGroupFilter)
        btnClearDone = findViewById(R.id.btnClearDone)
        tvProgress = findViewById(R.id.tvProgress)
        progressTasks = findViewById(R.id.progressTasks)
        rvTasks = findViewById(R.id.rvTasks)
        layoutEmpty = findViewById(R.id.layoutEmpty)
    }

    private fun setupRecyclerView() {
        adapter = TaskAdapter(
            onToggleDone = { task ->
                task.isDone = !task.isDone
                storage.saveTasks(tasks)
                refreshUi()
            },
            onDelete = { task ->
                tasks.removeAll { it.id == task.id }
                storage.saveTasks(tasks)
                refreshUi()
            }
        )
        rvTasks.layoutManager = LinearLayoutManager(this)
        rvTasks.adapter = adapter
    }

    private fun setupListeners() {
        btnAddTask.setOnClickListener { addTask() }

        etTaskInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addTask()
                true
            } else {
                false
            }
        }

        chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            currentFilter = when (checkedIds.firstOrNull()) {
                R.id.chipActive -> FilterMode.ACTIVE
                R.id.chipDone -> FilterMode.DONE
                else -> FilterMode.ALL
            }
            refreshUi()
        }

        btnClearDone.setOnClickListener {
            val doneCount = tasks.count { it.isDone }
            if (doneCount > 0) {
                tasks.removeAll { it.isDone }
                storage.saveTasks(tasks)
                refreshUi()
                Toast.makeText(
                    this,
                    getString(R.string.cleared_message, doneCount),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun addTask() {
        val text = etTaskInput.text.toString().trim()
        if (text.isEmpty()) {
            Toast.makeText(this, getString(R.string.task_empty_error), Toast.LENGTH_SHORT).show()
            return
        }

        val newTask = TaskItem(
            id = System.currentTimeMillis(),
            title = text,
            isDone = false
        )
        tasks.add(0, newTask)
        storage.saveTasks(tasks)
        etTaskInput.text.clear()
        refreshUi()
    }

    private fun refreshUi() {
        val total = tasks.size
        val done = tasks.count { it.isDone }
        val percent = if (total == 0) 0 else (done * 100) / total

        tvProgress.text = getString(R.string.progress_format, done, total)
        progressTasks.setProgressCompat(percent, true)
        btnClearDone.visibility = if (done > 0) View.VISIBLE else View.INVISIBLE

        val filtered = when (currentFilter) {
            FilterMode.ALL -> tasks.toList()
            FilterMode.ACTIVE -> tasks.filter { !it.isDone }
            FilterMode.DONE -> tasks.filter { it.isDone }
        }

        adapter.submitList(filtered)
        layoutEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        rvTasks.visibility = if (filtered.isEmpty()) View.GONE else View.VISIBLE
    }
}
