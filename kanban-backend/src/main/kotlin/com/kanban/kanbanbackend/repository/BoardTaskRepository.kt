package com.kanban.kanbanbackend.repository

import com.kanban.kanbanbackend.domain.BoardTask
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface BoardTaskRepository : JpaRepository<BoardTask, Long>