package com.kanban.kanbanbackend.dto

data class BoardColumnDto(
    val id: Long?,
    val name: String,
    val order: Int,
    val tasks: List<BoardTaskDto> = emptyList()
)
