package com.mahami.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class TaskStorage(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadTasks(): MutableList<TaskItem> {
        val raw = prefs.getString(KEY_TASKS, null) ?: return mutableListOf()
        val result = mutableListOf<TaskItem>()
        return try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    TaskItem(
                        id = obj.getLong("id"),
                        title = obj.getString("title"),
                        isDone = obj.optBoolean("isDone", false)
                    )
                )
            }
            result
        } catch (_: Exception) {
            mutableListOf()
        }
    }

    fun saveTasks(tasks: List<TaskItem>) {
        val array = JSONArray()
        for (task in tasks) {
            val obj = JSONObject()
            obj.put("id", task.id)
            obj.put("title", task.title)
            obj.put("isDone", task.isDone)
            array.put(obj)
        }
        prefs.edit().putString(KEY_TASKS, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "mahami_prefs"
        private const val KEY_TASKS = "tasks_json"
    }
}
