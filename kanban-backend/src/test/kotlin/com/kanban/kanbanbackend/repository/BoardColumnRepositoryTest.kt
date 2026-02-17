package com.kanban.kanbanbackend.repository

import com.kanban.kanbanbackend.domain.Board
import com.kanban.kanbanbackend.domain.BoardColumn
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BoardColumnRepositoryTest {

    @Autowired
    private lateinit var boardRepository: BoardRepository

    @Autowired
    private lateinit var boardColumnRepository: BoardColumnRepository

    private lateinit var testBoard: Board

    @BeforeEach
    fun setup() {
        testBoard = boardRepository.save(Board(name = "Test Board"))
    }

    @Test
    fun `should save and retrieve board column`() {
        // Given
        val column = BoardColumn(
            name = "To Do",
            board = testBoard,
            order = 1
        )

        // When
        val savedColumn = boardColumnRepository.save(column)

        // Then
        assertNotNull(savedColumn.id)
        assertEquals("To Do", savedColumn.name)
        assertEquals(1, savedColumn.order)
        assertEquals(testBoard.id, savedColumn.board?.id)
    }

    @Test
    fun `should find all columns by board`() {
        // Given
        boardColumnRepository.save(BoardColumn(name = "To Do", board = testBoard, order = 1))
        boardColumnRepository.save(BoardColumn(name = "In Progress", board = testBoard, order = 2))

        // When
        val columns = boardColumnRepository.findAll().filter { it.board?.id == testBoard.id }

        // Then
        assertTrue(columns.size >= 2)
    }
}
