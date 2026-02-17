package com.kanban.kanbanbackend.dto

data class BoardTaskDto(
    val id: Long?,
    val title: String,
    val description: String?,
    val order: Int
)
