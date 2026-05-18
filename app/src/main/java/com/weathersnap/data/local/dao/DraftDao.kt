package com.weathersnap.data.local.dao

import androidx.room.*
import com.weathersnap.data.local.entity.DraftReportEntity

/**
 * Room DAO for draft report persistence. Used to survive device rotation and backgrounding.
 */
@Dao
interface DraftDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateDraft(draft: DraftReportEntity)

    @Query("SELECT * FROM draft_reports WHERE draft_id = :draftId LIMIT 1")
    suspend fun getDraft(draftId: String): DraftReportEntity?

    @Query("DELETE FROM draft_reports WHERE draft_id = :draftId")
    suspend fun deleteDraft(draftId: String)

    @Query("DELETE FROM draft_reports")
    suspend fun clearAllDrafts()
}
