package com.kanban.kanbanbackend.repository

import com.kanban.kanbanbackend.domain.Board
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BoardRepositoryTest {

    @Autowired
    private lateinit var boardRepository: BoardRepository

    @Test
    fun `should save and retrieve board`() {
        // Given
        val board = Board(name = "Test Board")

        // When
        val savedBoard = boardRepository.save(board)

        // Then
        assertNotNull(savedBoard.id)
        assertEquals("Test Board", savedBoard.name)
    }

    @Test
    fun `should find all boards`() {
        // Given
        boardRepository.save(Board(name = "Board 1"))
        boardRepository.save(Board(name = "Board 2"))

        // When
        val boards = boardRepository.findAll()

        // Then
        assertTrue(boards.size >= 2)
    }

    @Test
    fun `should delete board`() {
        // Given
        val board = boardRepository.save(Board(name = "Test Board"))
        val boardId = board.id!!

        // When
        boardRepository.deleteById(boardId)

        // Then
        assertFalse(boardRepository.findById(boardId).isPresent)
    }
}
