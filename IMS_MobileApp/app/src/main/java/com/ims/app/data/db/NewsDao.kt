package com.ims.app.data.db

import androidx.room.*
import com.ims.app.data.model.NewsItem
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {
    @Query("SELECT * FROM news_items ORDER BY id DESC")
    fun getAll(): Flow<List<NewsItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: NewsItem): Long

    @Delete
    suspend fun delete(item: NewsItem)
}
