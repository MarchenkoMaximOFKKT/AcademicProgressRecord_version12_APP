package com.example.AcademicProgressRecord_version12.data

import androidx.room.withTransaction
import com.example.AcademicProgressRecord_version12.GradeComponent
import com.example.AcademicProgressRecord_version12.Subject
import com.example.AcademicProgressRecord_version12.data.local.AppDatabase
import com.example.AcademicProgressRecord_version12.data.local.ComponentDao
import com.example.AcademicProgressRecord_version12.data.local.SubjectDao
import com.example.AcademicProgressRecord_version12.domain.GradeCalculator
import com.example.AcademicProgressRecord_version12.domain.SubjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SubjectRepositoryImpl(
    private val db: AppDatabase,
    private val subjectDao: SubjectDao,
    private val componentDao: ComponentDao
) : SubjectRepository {

    override fun observeSubjects(): Flow<List<Subject>> =
        subjectDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun observeSubject(id: Int): Flow<Subject?> =
        subjectDao.getById(id).map { it?.toDomain() }

    override fun observeComponents(subjectId: Int): Flow<List<GradeComponent>> =
        componentDao.getBySubject(subjectId).map { list -> list.map { it.toDomain() } }

    override suspend fun saveSubject(subject: Subject) {
        db.withTransaction {
            subjectDao.upsert(subject.toEntity())
            if (subject.id != 0) recalculate(subject.id, onlyIfHasComponents = true)
        }
    }

    override suspend fun deleteSubject(id: Int) {
        db.withTransaction {
            componentDao.deleteBySubject(id)
            subjectDao.deleteById(id)
        }
    }

    override suspend fun saveComponent(component: GradeComponent) {
        db.withTransaction {
            componentDao.upsert(component.toEntity())
            recalculate(component.subjectId)
        }
    }

    override suspend fun deleteComponent(component: GradeComponent) {
        db.withTransaction {
            componentDao.deleteById(component.id)
            recalculate(component.subjectId)
        }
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