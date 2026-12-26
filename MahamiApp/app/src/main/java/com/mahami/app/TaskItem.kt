package com.mahami.app

data class TaskItem(
    val id: Long,
    val title: String,
    var isDone: Boolean = false
)
