package com.example.simpleapicompose.ui.theme

data class PostFilters(
    val query: String = "",
    val userId: Int? = null,     // null = todos
    val maxItems: Int? = null,   // null = sin límite
    val sortBy: SortBy = SortBy.NONE
)

enum class SortBy { NONE, TITLE_ASC, TITLE_DESC, ID_ASC, ID_DESC }
