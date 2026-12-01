package com.example.AcademicProgressRecord_version12.domain

sealed interface DataResult {
    data object Success : DataResult
    data class Error(val message: String) : DataResult
}