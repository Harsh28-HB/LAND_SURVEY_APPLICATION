package com.example.harshapplication.survey.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.harshapplication.survey.data.dao.SurveyDao
import com.example.harshapplication.survey.data.entity.SurveyEntity

@Database(
    entities = [SurveyEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun surveyDao(): SurveyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "survey_local_db"
                ).allowMainThreadQueries() // TODO: Remove this and use coroutines
                    .build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
