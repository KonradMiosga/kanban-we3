package com.kanban.kanbanbackend.dto

data class BoardDto(
    val id: Long?,
    val name: String,
    val columns: List<BoardColumnDto> = emptyList()
)
