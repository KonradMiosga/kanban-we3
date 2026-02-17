package com.kanban.kanbanbackend.repository

import com.kanban.kanbanbackend.domain.BoardColumn
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface BoardColumnRepository : JpaRepository<BoardColumn, Long>