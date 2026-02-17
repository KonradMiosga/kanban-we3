package com.kanban.kanbanbackend.dto

data class UpdateColumnRequest(
    val name: String,
    val order: Int
)
