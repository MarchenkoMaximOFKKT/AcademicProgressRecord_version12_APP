package com.example.AcademicProgressRecord_version12.data

import android.util.Log
import androidx.room.withTransaction
import com.example.AcademicProgressRecord_version12.GradeComponent
import com.example.AcademicProgressRecord_version12.Subject
import com.example.AcademicProgressRecord_version12.data.local.AppDatabase
import com.example.AcademicProgressRecord_version12.data.local.ComponentDao
import com.example.AcademicProgressRecord_version12.data.local.SubjectDao
import com.example.AcademicProgressRecord_version12.data.local.SubjectEntity
import com.example.AcademicProgressRecord_version12.data.remote.SupabaseDataSource
import com.example.AcademicProgressRecord_version12.domain.DataResult
import com.example.AcademicProgressRecord_version12.domain.GradeCalculator
import com.example.AcademicProgressRecord_version12.domain.SubjectRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SubjectRepositoryImpl(
    private val db: AppDatabase,
    private val subjectDao: SubjectDao,
    private val componentDao: ComponentDao,
    private val remote: SupabaseDataSource
) : SubjectRepository {

    override fun observeSubjects(): Flow<List<Subject>> =
        subjectDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun observeSubject(id: Int): Flow<Subject?> =
        subjectDao.getById(id).map { it?.toDomain() }

    override fun observeComponents(subjectId: Int): Flow<List<GradeComponent>> =
        componentDao.getBySubject(subjectId).map { list -> list.map { it.toDomain() } }

    override suspend fun refresh(): DataResult = call {
        val subjectRows = remote.getSubjects()
        val components = remote.getComponents().map { it.toDomain() }
        val subjects = subjectRows.map { row ->
            val own = components.filter { it.subjectId == row.id }
            val attendance = 100
            SubjectEntity(
                id = row.id,
                name = row.name,
                targetScore = row.targetScore,
                minAttendancePercent = row.minAttendancePercent,
                status = GradeCalculator.status(
                    row.targetScore, row.minAttendancePercent, attendance, own
                ).name,
                currentScore = GradeCalculator.currentScore(own),
                attendancePercent = attendance
            )
        }
        db.withTransaction {
            componentDao.deleteAll()
            subjectDao.deleteAll()
            subjectDao.insertAll(subjects)
            componentDao.insertAll(components.map { it.toEntity() })
        }
    }

    override suspend fun saveSubject(subject: Subject): DataResult = call {
        val id = if (subject.id == 0) {
            remote.insertSubject(subject)
        } else {
            remote.updateSubject(subject)
            subject.id
        }
        db.withTransaction {
            subjectDao.upsert(subject.copy(id = id).toEntity())
            recalculate(id, onlyIfHasComponents = true)
        }
    }

    override suspend fun deleteSubject(id: Int): DataResult = call {
        remote.deleteSubject(id)
        db.withTransaction {
            componentDao.deleteBySubject(id)
            subjectDao.deleteById(id)
        }
    }

    override suspend fun saveComponent(component: GradeComponent): DataResult = call {
        val id = if (component.id == 0) {
            remote.insertComponent(component)
        } else {
            remote.updateComponent(component)
            component.id
        }
        db.withTransaction {
            componentDao.upsert(component.copy(id = id).toEntity())
            recalculate(component.subjectId)
        }
    }

    override suspend fun deleteComponent(component: GradeComponent): DataResult = call {
        remote.deleteComponent(component.id)
        db.withTransaction {
            componentDao.deleteById(component.id)
            recalculate(component.subjectId)
        }
    }

    private suspend fun call(block: suspend () -> Unit): DataResult = try {
        block()
        DataResult.Success
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("SubjectRepository", "Помилка", e)
        DataResult.Error(e.message ?: "Помилка мережі")
    }

    private suspend fun recalculate(subjectId: Int, onlyIfHasComponents: Boolean = false) {
        val subject = subjectDao.getByIdOnce(subjectId) ?: return
        val components = componentDao.getBySubjectOnce(subjectId).map { it.toDomain() }
        if (onlyIfHasComponents && components.isEmpty()) return
        val status = GradeCalculator.status(
            subject.targetScore,
            subject.minAttendancePercent,
            subject.attendancePercent,
            components
        )
        subjectDao.upsert(
            subject.copy(
                currentScore = GradeCalculator.currentScore(components),
                status = status.name
            )
        )
    }
}