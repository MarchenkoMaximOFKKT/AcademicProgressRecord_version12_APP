package com.example.AcademicProgressRecord_version12.data

import com.example.AcademicProgressRecord_version12.GradeComponent
import com.example.AcademicProgressRecord_version12.Subject
import com.example.AcademicProgressRecord_version12.SubjectStatus
import com.example.AcademicProgressRecord_version12.data.local.ComponentEntity
import com.example.AcademicProgressRecord_version12.data.local.SubjectEntity
import com.example.AcademicProgressRecord_version12.data.remote.ComponentRow

fun SubjectEntity.toDomain() = Subject(
    id = id,
    name = name,
    targetScore = targetScore,
    minAttendancePercent = minAttendancePercent,
    status = SubjectStatus.entries.find { it.name == status } ?: SubjectStatus.SAFE,
    currentScore = currentScore,
    attendancePercent = attendancePercent
)

fun Subject.toEntity() = SubjectEntity(
    id = id,
    name = name,
    targetScore = targetScore,
    minAttendancePercent = minAttendancePercent,
    status = status.name,
    currentScore = currentScore,
    attendancePercent = attendancePercent
)

fun ComponentEntity.toDomain() = GradeComponent(id, subjectId, name, weight, maxScore, score)

fun GradeComponent.toEntity() = ComponentEntity(id, subjectId, name, weight, maxScore, score)

fun ComponentRow.toDomain() = GradeComponent(id, subjectId, name, weight, maxScore, score)