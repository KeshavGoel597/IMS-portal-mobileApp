package com.ims.app.data.db

import androidx.room.*
import com.ims.app.data.model.CustomFormField
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomFormDao {
    @Query("SELECT * FROM custom_form_fields WHERE formType = :formType ORDER BY fieldOrder")
    fun getByFormType(formType: String): Flow<List<CustomFormField>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(field: CustomFormField): Long

    @Update
    suspend fun update(field: CustomFormField)

    @Delete
    suspend fun delete(field: CustomFormField)

    @Query("DELETE FROM custom_form_fields WHERE formType = :formType")
    suspend fun deleteAllByFormType(formType: String)
}
