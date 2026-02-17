package com.kanban.kanbanbackend.service

import com.kanban.kanbanbackend.dto.*
import com.kanban.kanbanbackend.domain.*
import com.kanban.kanbanbackend.exception.ResourceNotFoundException
import com.kanban.kanbanbackend.repository.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class BoardService(
    private val boardRepository: BoardRepository,
    private val boardColumnRepository: BoardColumnRepository,
    private val boardTaskRepository: BoardTaskRepository
) {
    fun createBoard(request: CreateBoardRequest): BoardDto {
        val board = Board(name = request.name)
        val saved = boardRepository.save(board)
        
        // Create default columns
        val defaultColumns = listOf("To Do", "In Progress", "Completed")
        val createdColumns = defaultColumns.mapIndexed { index, columnName ->
            val column = BoardColumn(
                name = columnName,
                board = saved,
                order = index
            )
            boardColumnRepository.save(column)
        }
        
        // Return DTO with created columns
        return BoardDto(
            id = saved.id,
            name = saved.name,
            columns = createdColumns.map { it.toDto() }
        )
    }

    fun getAllBoards(): List<BoardDto> {
        return boardRepository.findAll().map { it.toDto() }
    }

    fun getBoardById(id: Long): BoardDto {
        val board = boardRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Board not found with id $id") }
        return board.toDto()
    }

    fun updateBoard(id: Long, request: UpdateBoardRequest): BoardDto {
        val board = boardRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Board not found with id $id") }

        board.name = request.name
        val updated = boardRepository.save(board)
        return updated.toDto()
    }

    fun createColumn(boardId: Long, request: CreateColumnRequest): BoardColumnDto {
        val board = boardRepository.findById(boardId)
            .orElseThrow { ResourceNotFoundException("Board not found with id $boardId") }
        
        val order = if (request.order == 0) {
            board.columns.maxOfOrNull { it.order }?.plus(1) ?: 0
        } else {
            request.order
        }
        
        val column = BoardColumn(
            name = request.name,
            board = board,
            order = order
        )
        val saved = boardColumnRepository.save(column)
        return saved.toDto()
    }

    fun getColumnsByBoardId(boardId: Long): List<BoardColumnDto> {
        val board = boardRepository.findById(boardId)
            .orElseThrow { ResourceNotFoundException("Board not found with id $boardId") }
        return board.columns.sortedBy { it.order }.map { it.toDto() }
    }

    fun getColumnById(columnId: Long): BoardColumnDto {
        val column = boardColumnRepository.findById(columnId)
            .orElseThrow { ResourceNotFoundException("Column not found with id $columnId") }
        return column.toDto()
    }

    fun updateColumn(columnId: Long, request: UpdateColumnRequest): BoardColumnDto {
        val column = boardColumnRepository.findById(columnId)
            .orElseThrow { ResourceNotFoundException("Column not found with id $columnId") }

        column.name = request.name
        column.order = request.order
        val updated = boardColumnRepository.save(column)
        return updated.toDto()
    }

    fun createTask(columnId: Long, request: CreateTaskRequest): BoardTaskDto {
        val column = boardColumnRepository.findById(columnId)
            .orElseThrow { ResourceNotFoundException("Column not found with id $columnId") }
        
        val task = BoardTask(
            title = request.title,
            description = request.description,
            boardColumn = column,
            order = request.order
        )
        val saved = boardTaskRepository.save(task)
        return saved.toDto()
    }

    fun getTasksByColumnId(columnId: Long): List<BoardTaskDto> {
        val column = boardColumnRepository.findById(columnId)
            .orElseThrow { ResourceNotFoundException("Column not found with id $columnId") }
        return column.task.sortedBy { it.order }.map { it.toDto() }
    }

    fun moveTask(taskId: Long, targetColumnId: Long): BoardTaskDto {
        val task = boardTaskRepository.findById(taskId)
            .orElseThrow { ResourceNotFoundException("Task not found with id $taskId") }
        
        val newColumn = boardColumnRepository.findById(targetColumnId)
            .orElseThrow { ResourceNotFoundException("Column not found with id $targetColumnId") }
        
        task.boardColumn = newColumn
        val updated = boardTaskRepository.save(task)
        return updated.toDto()
    }
    
    fun updateTask(taskId: Long, request: CreateTaskRequest): BoardTaskDto {
        val task = boardTaskRepository.findById(taskId)
            .orElseThrow { ResourceNotFoundException("Task not found with id $taskId") }
        
        task.title = request.title
        task.description = request.description
        if (request.order != null) {
            task.order = request.order
        }
        
        val updated = boardTaskRepository.save(task)
        return updated.toDto()
    }
    
    fun deleteTask(taskId: Long) {
        if (!boardTaskRepository.existsById(taskId)) {
            throw ResourceNotFoundException("Task not found with id $taskId")
        }
        boardTaskRepository.deleteById(taskId)
    }
    
    fun deleteBoard(id: Long) {
        if (!boardRepository.existsById(id)) {
            throw ResourceNotFoundException("Board not found with id $id")
        }
        boardRepository.deleteById(id)
    }

    fun deleteColumn(columnId: Long) {
        if (!boardColumnRepository.existsById(columnId)) {
            throw ResourceNotFoundException("Column not found with id $columnId")
        }
        boardColumnRepository.deleteById(columnId)
    }

    private fun Board.toDto() = BoardDto(
        id = id,
        name = name,
        columns = columns.sortedBy { it.order }.map { it.toDto() }
    )

    private fun BoardColumn.toDto() = BoardColumnDto(
        id = id,
        name = name,
        order = order,
        tasks = task.sortedBy { it.order }.map { it.toDto() }
    )

    private fun BoardTask.toDto() = BoardTaskDto(
        id = id,
        title = title,
        description = description,
        order = order
    )
}
