package com.kanban.kanbanbackend.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class CreateColumnRequest(
    val name: String,
    @JsonProperty(defaultValue = "0")
    val order: Int = 0
)
