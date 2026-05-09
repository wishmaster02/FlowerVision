package com.example.flowervision.domain.util

object Validator {
    private val regexForSearch = Regex("^[a-zA-Z ]+$")

    fun validateSearchInputValue(input: String?): Boolean {
        return !input.isNullOrEmpty() && input.replace(" ", "").isNotEmpty() && regexForSearch.matches(input)
    }
}