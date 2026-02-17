package com.kanban.kanbanbackend.dto

data class CreateTaskRequest(
    val title: String,
    val description: String?,
    val order: Int
)
