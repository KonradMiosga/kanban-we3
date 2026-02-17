package com.kanban.kanbanbackend.domain

import com.fasterxml.jackson.annotation.*
import jakarta.persistence.*

@Entity
@Table(name = "board_columns")
class BoardColumn (
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false)
    var name: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_id", nullable = false)
    @JsonBackReference("boardRef")
    var board: Board?,

    @Column(name = "column_order", nullable = false)
    var order: Int,

    @OneToMany(mappedBy = "boardColumn", cascade = [CascadeType.ALL], orphanRemoval = true)
    @JsonBackReference("boardColumnRef")
    val task: MutableList<BoardTask> = mutableListOf(),
)