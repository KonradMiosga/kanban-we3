package com.kanban.kanbanbackend.domain

import com.fasterxml.jackson.annotation.JsonBackReference
import jakarta.persistence.*

@Entity
@Table(name = "board_tasks")
class BoardTask (
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false)
    var title: String,

    @Column(columnDefinition = "TEXT")
    var description: String?,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_column_id", nullable = false)
    @JsonBackReference("boardColumnRef")
    var boardColumn: BoardColumn?,

    @Column(name = "task_order", nullable = false)
    var order: Int,
    )