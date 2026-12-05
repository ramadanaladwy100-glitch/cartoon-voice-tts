package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM cloned_voices ORDER BY createdAt DESC")
    fun observeClonedVoices(): Flow<List<ClonedVoiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClonedVoice(entity: ClonedVoiceEntity): Long

    @Query("DELETE FROM cloned_voices WHERE id = :id")
    suspend fun deleteClonedVoice(id: Long)

    @Query("SELECT * FROM generated_clips ORDER BY createdAt DESC")
    fun observeGeneratedClips(): Flow<List<GeneratedClipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeneratedClip(entity: GeneratedClipEntity): Long

    @Query("DELETE FROM generated_clips WHERE id = :id")
    suspend fun deleteGeneratedClip(id: Long)
}
