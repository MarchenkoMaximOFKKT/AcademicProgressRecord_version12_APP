package com.example.AcademicProgressRecord_version12.data.remote

import com.example.AcademicProgressRecord_version12.GradeComponent
import com.example.AcademicProgressRecord_version12.Subject
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

class SupabaseDataSource(
    private val client: SupabaseClient,
    private val deviceId: String
) {
    suspend fun getSubjects(): List<SubjectRow> =
        client.from("subjects").select {
            filter { eq("device_id", deviceId) }
        }.decodeList<SubjectRow>()

    suspend fun getComponents(): List<ComponentRow> =
        client.from("components").select {
            filter { eq("device_id", deviceId) }
        }.decodeList<ComponentRow>()

    suspend fun insertSubject(s: Subject): Int =
        client.from("subjects")
            .insert(s.toWrite()) { select(Columns.list("id")) }
            .decodeSingle<IdRow>().id

    suspend fun updateSubject(s: Subject) {
        client.from("subjects").update(s.toWrite()) {
            filter { eq("id", s.id); eq("device_id", deviceId) }
        }
    }

    suspend fun deleteSubject(id: Int) {
        client.from("subjects").delete {
            filter { eq("id", id); eq("device_id", deviceId) }
        }
    }

    suspend fun insertComponent(c: GradeComponent): Int =
        client.from("components")
            .insert(c.toWrite()) { select(Columns.list("id")) }
            .decodeSingle<IdRow>().id

    suspend fun updateComponent(c: GradeComponent) {
        client.from("components").update(c.toWrite()) {
            filter { eq("id", c.id); eq("device_id", deviceId) }
        }
    }

    suspend fun deleteComponent(id: Int) {
        client.from("components").delete {
            filter { eq("id", id); eq("device_id", deviceId) }
        }
    }

    private fun Subject.toWrite() =
        SubjectWrite(deviceId, name, targetScore, minAttendancePercent)

    private fun GradeComponent.toWrite() =
        ComponentWrite(deviceId, subjectId, name, weight, maxScore, score)
}

@kotlinx.serialization.Serializable
private data class IdRow(val id: Int)