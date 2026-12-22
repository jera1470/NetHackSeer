package com.example.nethackseer.data.model

data class ObjectReferenceData(
    val tables: List<ObjectTable> = emptyList(),
    val formulas: List<ObjectFormula> = emptyList()
)

data class ObjectTable(
    val title: String,
    val headers: List<String>,
    val rows: List<List<String>>,
    val note: String? = null,
    val matchEffect: String? = null
)

data class ObjectFormula(
    val label: String,
    val expression: String,
    val note: String? = null,
    val matchEffect: String? = null
)
