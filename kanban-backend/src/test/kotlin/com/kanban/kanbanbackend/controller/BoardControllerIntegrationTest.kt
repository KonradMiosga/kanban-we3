package com.kanban.kanbanbackend.controller

import com.kanban.kanbanbackend.domain.Board
import com.kanban.kanbanbackend.domain.BoardColumn
import com.kanban.kanbanbackend.dto.CreateBoardRequest
import com.kanban.kanbanbackend.dto.CreateColumnRequest
import com.kanban.kanbanbackend.dto.UpdateBoardRequest
import com.kanban.kanbanbackend.dto.UpdateColumnRequest
import com.kanban.kanbanbackend.repository.BoardColumnRepository
import com.kanban.kanbanbackend.repository.BoardRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BoardControllerIntegrationTest {

    @LocalServerPort
    private var port: Int = 0

    private lateinit var webClient: WebTestClient

    @Autowired
    private lateinit var boardRepository: BoardRepository

    @Autowired
    private lateinit var boardColumnRepository: BoardColumnRepository

    @BeforeEach
    fun setup() {
        webClient = WebTestClient.bindToServer()
            .baseUrl("http://localhost:$port")
            .build()
        boardColumnRepository.deleteAll()
        boardRepository.deleteAll()
    }

    @Test
    fun `should create board and return 201`() {
        val request = CreateBoardRequest(name = "New Board")

        webClient.post()
            .uri("/api/boards")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isCreated
            .expectBody()
            .jsonPath("$.id").exists()
            .jsonPath("$.name").isEqualTo("New Board")
            .jsonPath("$.columns").isArray
    }

    @Test
    fun `should get all boards and return 200`() {
        boardRepository.save(Board(name = "Board 1"))
        boardRepository.save(Board(name = "Board 2"))

        webClient.get()
            .uri("/api/boards")
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$").isArray
            .jsonPath("$.length()").isEqualTo(2)
    }

    @Test
    fun `should get board by id and return 200`() {
        val board = boardRepository.save(Board(name = "Test Board"))

        webClient.get()
            .uri("/api/boards/${board.id}")
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.id").isEqualTo(board.id!!)
            .jsonPath("$.name").isEqualTo("Test Board")
    }

    @Test
    fun `should update board and return 200`() {
        val board = boardRepository.save(Board(name = "Old Name"))
        val request = UpdateBoardRequest(name = "Updated Name")

        webClient.put()
            .uri("/api/boards/${board.id}")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.id").isEqualTo(board.id!!)
            .jsonPath("$.name").isEqualTo("Updated Name")
    }

    @Test
    fun `should return 404 when board not found`() {
        webClient.get()
            .uri("/api/boards/999")
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `should delete board and return 204`() {
        val board = boardRepository.save(Board(name = "Board to Delete"))

        webClient.delete()
            .uri("/api/boards/${board.id}")
            .exchange()
            .expectStatus().isNoContent

        webClient.get()
            .uri("/api/boards/${board.id}")
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `should create column for board and return 201`() {
        val board = boardRepository.save(Board(name = "Board with Column"))
        val request = CreateColumnRequest(name = "To Do", order = 1)

        webClient.post()
            .uri("/api/boards/${board.id}/columns")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isCreated
            .expectBody()
            .jsonPath("$.id").exists()
            .jsonPath("$.name").isEqualTo("To Do")
            .jsonPath("$.order").isEqualTo(1)
    }

    @Test
    fun `should get all columns for board and return 200`() {
        val board = boardRepository.save(Board(name = "Board"))

        webClient.get()
            .uri("/api/boards/${board.id}/columns")
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$").isArray
    }

    @Test
    fun `should get column by id and return 200`() {
        val board = boardRepository.save(Board(name = "Board"))
        val column = boardColumnRepository.save(
            BoardColumn(
                name = "Backlog",
                board = board,
                order = 0
            )
        )

        webClient.get()
            .uri("/api/boards/columns/${column.id}")
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.id").isEqualTo(column.id!!)
            .jsonPath("$.name").isEqualTo("Backlog")
            .jsonPath("$.order").isEqualTo(0)
    }

    @Test
    fun `should update column and return 200`() {
        val board = boardRepository.save(Board(name = "Board"))
        val column = boardColumnRepository.save(
            BoardColumn(
                name = "Backlog",
                board = board,
                order = 0
            )
        )
        val request = UpdateColumnRequest(name = "Doing", order = 1)

        webClient.put()
            .uri("/api/boards/columns/${column.id}")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.id").isEqualTo(column.id!!)
            .jsonPath("$.name").isEqualTo("Doing")
            .jsonPath("$.order").isEqualTo(1)
    }

    @Test
    fun `should delete column and return 204`() {
        val board = boardRepository.save(Board(name = "Board"))
        val column = boardColumnRepository.save(
            BoardColumn(
                name = "Backlog",
                board = board,
                order = 0
            )
        )

        webClient.delete()
            .uri("/api/boards/columns/${column.id}")
            .exchange()
            .expectStatus().isNoContent

        webClient.get()
            .uri("/api/boards/columns/${column.id}")
            .exchange()
            .expectStatus().isNotFound
    }
}
