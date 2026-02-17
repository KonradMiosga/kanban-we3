package com.kanban.kanbanbackend.controller

import com.kanban.kanbanbackend.domain.Board
import com.kanban.kanbanbackend.domain.BoardColumn
import com.kanban.kanbanbackend.domain.BoardTask
import com.kanban.kanbanbackend.dto.CreateTaskRequest
import com.kanban.kanbanbackend.repository.BoardColumnRepository
import com.kanban.kanbanbackend.repository.BoardRepository
import com.kanban.kanbanbackend.repository.BoardTaskRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BoardTaskControllerIntegrationTest {

    @LocalServerPort
    private var port: Int = 0

    private lateinit var webClient: WebTestClient

    @Autowired
    private lateinit var boardRepository: BoardRepository

    @Autowired
    private lateinit var boardColumnRepository: BoardColumnRepository

    @Autowired
    private lateinit var boardTaskRepository: BoardTaskRepository

    private lateinit var testBoard: Board
    private lateinit var testColumn: BoardColumn

    @BeforeEach
    fun setup() {
        webClient = WebTestClient.bindToServer()
            .baseUrl("http://localhost:$port")
            .build()
        
        boardTaskRepository.deleteAll()
        boardColumnRepository.deleteAll()
        boardRepository.deleteAll()

        testBoard = boardRepository.save(Board(name = "Test Board"))
        testColumn = boardColumnRepository.save(
            BoardColumn(
                name = "To Do",
                board = testBoard,
                order = 1
            )
        )
    }

    @Test
    fun `should create task and return 201`() {
        val request = CreateTaskRequest(
            title = "New Task",
            description = "Task description",
            order = 1
        )

        webClient.post()
            .uri("/api/boardcolumns/${testColumn.id}/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isCreated
            .expectBody()
            .jsonPath("$.id").exists()
            .jsonPath("$.title").isEqualTo("New Task")
            .jsonPath("$.description").isEqualTo("Task description")
    }

    @Test
    fun `should get all tasks for column and return 200`() {
        boardTaskRepository.save(
            BoardTask(
                title = "Task 1",
                description = "Description 1",
                boardColumn = testColumn,
                order = 1
            )
        )
        boardTaskRepository.save(
            BoardTask(
                title = "Task 2",
                description = "Description 2",
                boardColumn = testColumn,
                order = 2
            )
        )

        webClient.get()
            .uri("/api/boardcolumns/${testColumn.id}/tasks")
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$").isArray
            .jsonPath("$.length()").isEqualTo(2)
    }

    @Test
    fun `should update task and return 200`() {
        val task = boardTaskRepository.save(
            BoardTask(
                title = "Original Title",
                description = "Original Description",
                boardColumn = testColumn,
                order = 1
            )
        )

        val updateRequest = CreateTaskRequest(
            title = "Updated Title",
            description = "Updated Description",
            order = 1
        )

        webClient.put()
            .uri("/api/tasks/${task.id}")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(updateRequest)
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.id").isEqualTo(task.id!!)
            .jsonPath("$.title").isEqualTo("Updated Title")
            .jsonPath("$.description").isEqualTo("Updated Description")
    }

    @Test
    fun `should delete task and return 204`() {
        val task = boardTaskRepository.save(
            BoardTask(
                title = "Task to Delete",
                description = null,
                boardColumn = testColumn,
                order = 1
            )
        )

        webClient.delete()
            .uri("/api/tasks/${task.id}")
            .exchange()
            .expectStatus().isNoContent
    }

    @Test
    fun `should move task to different column and return 200`() {
        val targetColumn = boardColumnRepository.save(
            BoardColumn(
                name = "In Progress",
                board = testBoard,
                order = 2
            )
        )

        val task = boardTaskRepository.save(
            BoardTask(
                title = "Task to Move",
                description = null,
                boardColumn = testColumn,
                order = 1
            )
        )

        webClient.put()
            .uri("/api/tasks/${task.id}/move/${targetColumn.id}")
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.id").exists()
    }

    @Test
    fun `should return 404 when column not found`() {
        webClient.get()
            .uri("/api/boardcolumns/999/tasks")
            .exchange()
            .expectStatus().isNotFound
    }
}
