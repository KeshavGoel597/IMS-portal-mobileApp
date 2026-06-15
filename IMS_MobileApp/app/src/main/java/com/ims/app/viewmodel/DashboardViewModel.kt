package com.ims.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.ims.app.data.db.AppDatabase
import com.ims.app.data.model.NewsItem
import com.ims.app.data.repository.AttendanceRepository
import kotlinx.coroutines.flow.Flow

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AttendanceRepository

    val allNews: Flow<List<NewsItem>>

    init {
        val db = AppDatabase.getDatabase(application)
        repository = AttendanceRepository(db.attendanceDao(), db.newsDao())
        allNews = repository.allNews
    }
}
