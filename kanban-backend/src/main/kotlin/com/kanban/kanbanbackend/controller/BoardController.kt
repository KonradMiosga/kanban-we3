package com.kanban.kanbanbackend.controller

import com.kanban.kanbanbackend.dto.*
import com.kanban.kanbanbackend.service.BoardService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/boards")
class BoardController(private val boardService: BoardService) {
    
    @PostMapping
    fun createBoard(@RequestBody request: CreateBoardRequest): ResponseEntity<BoardDto> {
        val board = boardService.createBoard(request)
        return ResponseEntity(board, HttpStatus.CREATED)
    }

    @GetMapping
    fun getAllBoards(): ResponseEntity<List<BoardDto>> {
        val boards = boardService.getAllBoards()
        return ResponseEntity(boards, HttpStatus.OK)
    }

    @GetMapping("/{id}")
    fun getBoardById(@PathVariable id: Long): ResponseEntity<BoardDto> {
        val board = boardService.getBoardById(id)
        return ResponseEntity(board, HttpStatus.OK)
    }

    @PutMapping("/{id}")
    fun updateBoard(
        @PathVariable id: Long,
        @RequestBody request: UpdateBoardRequest
    ): ResponseEntity<BoardDto> {
        val board = boardService.updateBoard(id, request)
        return ResponseEntity(board, HttpStatus.OK)
    }

    @PostMapping("/{boardId}/columns")
    fun createColumn(
        @PathVariable boardId: Long,
        @RequestBody request: CreateColumnRequest
    ): ResponseEntity<BoardColumnDto> {
        val column = boardService.createColumn(boardId, request)
        return ResponseEntity(column, HttpStatus.CREATED)
    }

    @GetMapping("/{boardId}/columns")
    fun getColumns(@PathVariable boardId: Long): ResponseEntity<List<BoardColumnDto>> {
        val columns = boardService.getColumnsByBoardId(boardId)
        return ResponseEntity(columns, HttpStatus.OK)
    }

    @GetMapping("/columns/{columnId}")
    fun getColumnById(@PathVariable columnId: Long): ResponseEntity<BoardColumnDto> {
        val column = boardService.getColumnById(columnId)
        return ResponseEntity(column, HttpStatus.OK)
    }

    @PutMapping("/columns/{columnId}")
    fun updateColumn(
        @PathVariable columnId: Long,
        @RequestBody request: UpdateColumnRequest
    ): ResponseEntity<BoardColumnDto> {
        val column = boardService.updateColumn(columnId, request)
        return ResponseEntity(column, HttpStatus.OK)
    }

    @DeleteMapping("/columns/{columnId}")
    fun deleteColumn(@PathVariable columnId: Long): ResponseEntity<Void> {
        boardService.deleteColumn(columnId)
        return ResponseEntity.noContent().build()
    }
    
    @DeleteMapping("/{id}")
    fun deleteBoard(@PathVariable id: Long): ResponseEntity<Void> {
        boardService.deleteBoard(id)
        return ResponseEntity.noContent().build()
    }
}
