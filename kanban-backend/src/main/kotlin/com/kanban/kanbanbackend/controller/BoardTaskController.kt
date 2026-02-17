package com.kanban.kanbanbackend.controller

import com.kanban.kanbanbackend.dto.*
import com.kanban.kanbanbackend.service.BoardService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
class BoardTaskController(private val boardService: BoardService) {
    
    @PostMapping("/api/boardcolumns/{boardColumnId}/tasks")
    fun createTask(
        @PathVariable boardColumnId: Long,
        @RequestBody request: CreateTaskRequest
    ): ResponseEntity<BoardTaskDto> {
        val task = boardService.createTask(boardColumnId, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(task)
    }

    @GetMapping("/api/boardcolumns/{boardColumnId}/tasks")
    fun getTasks(@PathVariable boardColumnId: Long): ResponseEntity<List<BoardTaskDto>> {
        val tasks = boardService.getTasksByColumnId(boardColumnId)
        return ResponseEntity.ok(tasks)
    }
    
    @PutMapping("/api/tasks/{taskId}/move/{targetColumnId}")
    fun moveTask(
        @PathVariable taskId: Long,
        @PathVariable targetColumnId: Long
    ): ResponseEntity<BoardTaskDto> {
        val task = boardService.moveTask(taskId, targetColumnId)
        return ResponseEntity.ok(task)
    }
    
    @PutMapping("/api/tasks/{taskId}")
    fun updateTask(
        @PathVariable taskId: Long,
        @RequestBody request: CreateTaskRequest
    ): ResponseEntity<BoardTaskDto> {
        val task = boardService.updateTask(taskId, request)
        return ResponseEntity.ok(task)
    }

    @DeleteMapping("/api/tasks/{taskId}")
    fun deleteTask(@PathVariable taskId: Long): ResponseEntity<Void> {
        boardService.deleteTask(taskId)
        return ResponseEntity.noContent().build()
    }
}
