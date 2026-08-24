package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entities.ArticleEntity
import com.example.data.local.entities.EventEntity
import com.example.data.local.entities.VideoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {
  @Query("SELECT * FROM articles ORDER BY cachedAt DESC")
  fun getAllArticles(): Flow<List<ArticleEntity>>

  @Query("SELECT * FROM articles WHERE id = :id")
  suspend fun getArticleById(id: String): ArticleEntity?

  @Query("SELECT * FROM articles WHERE isBookmarked = 1")
  fun getBookmarkedArticles(): Flow<List<ArticleEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertArticles(articles: List<ArticleEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertArticle(article: ArticleEntity)

  @Query("UPDATE articles SET isBookmarked = :isBookmarked WHERE id = :id")
  suspend fun updateBookmarkStatus(id: String, isBookmarked: Boolean)

  @Query("UPDATE articles SET isLiked = :isLiked, likesCount = likesCount + :delta WHERE id = :id")
  suspend fun updateLikeStatus(id: String, isLiked: Boolean, delta: Int)

  @Query("DELETE FROM articles WHERE id = :id")
  suspend fun deleteArticle(id: String)
}

@Dao
interface EventDao {
  @Query("SELECT * FROM events")
  fun getAllEvents(): Flow<List<EventEntity>>

  @Query("SELECT * FROM events WHERE isSaved = 1")
  fun getSavedEvents(): Flow<List<EventEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEvents(events: List<EventEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEvent(event: EventEntity)

  @Query("UPDATE events SET isSaved = :isSaved WHERE id = :id")
  suspend fun updateSavedStatus(id: String, isSaved: Boolean)

  @Query("UPDATE events SET hasReminder = :hasReminder WHERE id = :id")
  suspend fun updateReminderStatus(id: String, hasReminder: Boolean)
}

@Dao
interface VideoDao {
  @Query("SELECT * FROM videos")
  fun getAllVideos(): Flow<List<VideoEntity>>

  @Query("SELECT * FROM videos WHERE isBookmarked = 1")
  fun getBookmarkedVideos(): Flow<List<VideoEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertVideos(videos: List<VideoEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertVideo(video: VideoEntity)

  @Query("UPDATE videos SET isBookmarked = :isBookmarked WHERE id = :id")
  suspend fun updateBookmarkStatus(id: String, isBookmarked: Boolean)
}
