package com.mandirimco.movieapp.domain.models

data class PageResult<T>(
    val items: List<T>,
    val page: Int,
    val totalPages: Int,
) {
    val hasNextPage: Boolean get() = page < totalPages
}