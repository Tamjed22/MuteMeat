package com.mutemate.smartsilence

data class SilentSchedule(
    val id: Long,
    val name: String,
    val startMinutes: Int,
    val endMinutes: Int,
    val mode: String,
    val days: Set<Int>,
    val enabled: Boolean = true
)
