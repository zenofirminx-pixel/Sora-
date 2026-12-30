package com.sorachat.app.model

/** Real stages of a request, in the order they happen. */
enum class GenerationStep { SENDING, READING_FILE, HISTORY, THINKING, RECEIVING }
