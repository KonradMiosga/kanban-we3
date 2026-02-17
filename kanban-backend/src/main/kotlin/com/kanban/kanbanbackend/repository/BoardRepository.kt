package com.kanban.kanbanbackend.repository

import com.kanban.kanbanbackend.domain.Board
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface BoardRepository : JpaRepository<Board, Long>