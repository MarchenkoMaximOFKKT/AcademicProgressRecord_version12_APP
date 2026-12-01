package com.example.AcademicProgressRecord_version12

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.example.AcademicProgressRecord_version12.data.SubjectRepositoryImpl
import com.example.AcademicProgressRecord_version12.data.local.AppDatabase
import com.example.AcademicProgressRecord_version12.data.remote.SupabaseDataSource
import com.example.AcademicProgressRecord_version12.domain.SubjectRepository
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import java.util.UUID

class AppContainer(context: Context) {
    private val db: AppDatabase = Room
        .databaseBuilder(context, AppDatabase::class.java, "app.db")
        .fallbackToDestructiveMigration(true)
        .build()

    private val supabase = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_KEY
    ) {
        install(Postgrest)
    }

    private val remote = SupabaseDataSource(supabase, deviceId(context))

    val subjectRepository: SubjectRepository =
        SubjectRepositoryImpl(db, db.subjectDao(), db.componentDao(), remote)

    private fun deviceId(context: Context): String {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        return prefs.getString("device_id", null) ?: UUID.randomUUID().toString().also {
            prefs.edit().putString("device_id", it).apply()
        }
    }
}

class AcademicApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}