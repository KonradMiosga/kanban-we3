package com.kanban.kanbanbackend.repository

import com.kanban.kanbanbackend.domain.Board
import com.kanban.kanbanbackend.domain.BoardColumn
import com.kanban.kanbanbackend.domain.BoardTask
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
class BoardTaskRepositoryTest {

    @Autowired
    private lateinit var boardRepository: BoardRepository

    @Autowired
    private lateinit var boardColumnRepository: BoardColumnRepository

    @Autowired
    private lateinit var boardTaskRepository: BoardTaskRepository

    private lateinit var testColumn: BoardColumn

    @BeforeEach
    fun setup() {
        val board = boardRepository.save(Board(name = "Test Board"))
        testColumn = boardColumnRepository.save(
            BoardColumn(name = "To Do", board = board, order = 1)
        )
    }

    @Test
    fun `should save and retrieve board task`() {
        // Given
        val task = BoardTask(
            title = "Test Task",
            description = "Test Description",
            boardColumn = testColumn,
            order = 1
        )

        // When
        val savedTask = boardTaskRepository.save(task)

        // Then
        assertNotNull(savedTask.id)
        assertEquals("Test Task", savedTask.title)
        assertEquals("Test Description", savedTask.description)
        assertEquals(1, savedTask.order)
    }

    @Test
    fun `should find all tasks by column`() {
        // Given
        boardTaskRepository.save(BoardTask(title = "Task 1", description = null, boardColumn = testColumn, order = 1))
        boardTaskRepository.save(BoardTask(title = "Task 2", description = null, boardColumn = testColumn, order = 2))

        // When
        val tasks = boardTaskRepository.findAll().filter { it.boardColumn?.id == testColumn.id }

        // Then
        assertTrue(tasks.size >= 2)
    }
}
