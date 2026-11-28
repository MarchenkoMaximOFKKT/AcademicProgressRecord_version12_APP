package com.example.AcademicProgressRecord_version12.domain

import com.example.AcademicProgressRecord_version12.GradeComponent
import com.example.AcademicProgressRecord_version12.SubjectStatus

object GradeCalculator {
    fun currentScore(components: List<GradeComponent>): Double =
        components.filter { it.score != null }
            .sumOf { it.score!! / it.maxScore * it.weight }

    fun status(
        targetScore: Int,
        minAttendancePercent: Int,
        attendancePercent: Int,
        components: List<GradeComponent>
    ): SubjectStatus {
        val current = currentScore(components)
        val remainingWeight = components.filter { it.score == null }.sumOf { it.weight }
        val maxPossible = current + remainingWeight
        val needed = targetScore - current

        val byGrades = when {
            components.isEmpty() -> SubjectStatus.SAFE
            maxPossible < targetScore -> SubjectStatus.CRITICAL
            remainingWeight > 0 && needed > 0 && needed / remainingWeight * 100 > 85 ->
                SubjectStatus.AT_RISK
            else -> SubjectStatus.SAFE
        }
        val byAttendance =
            if (attendancePercent < minAttendancePercent) SubjectStatus.CRITICAL
            else SubjectStatus.SAFE

        return if (byGrades.ordinal >= byAttendance.ordinal) byGrades else byAttendance
    }
}