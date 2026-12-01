package com.example.AcademicProgressRecord_version12.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SubjectRow(
    val id: Int,
    @SerialName("device_id") val deviceId: String,
    val name: String,
    @SerialName("target_score") val targetScore: Int,
    @SerialName("min_attendance_percent") val minAttendancePercent: Int
)

@Serializable
data class SubjectWrite(
    @SerialName("device_id") val deviceId: String,
    val name: String,
    @SerialName("target_score") val targetScore: Int,
    @SerialName("min_attendance_percent") val minAttendancePercent: Int
)

@Serializable
data class ComponentRow(
    val id: Int,
    @SerialName("device_id") val deviceId: String,
    @SerialName("subject_id") val subjectId: Int,
    val name: String,
    val weight: Double,
    @SerialName("max_score") val maxScore: Double,
    val score: Double? = null
)

@Serializable
data class ComponentWrite(
    @SerialName("device_id") val deviceId: String,
    @SerialName("subject_id") val subjectId: Int,
    val name: String,
    val weight: Double,
    @SerialName("max_score") val maxScore: Double,
    val score: Double? = null
)