package com.braukalender.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BeerDao {
    @Query("SELECT * FROM beers ORDER BY brewDateEpochDay ASC, id ASC")
    fun observeAll(): Flow<List<BeerEntity>>

    @Query("SELECT * FROM beers WHERE id = :id")
    fun observeById(id: Long): Flow<BeerEntity?>

    @Insert
    suspend fun insert(beer: BeerEntity): Long

    @Update
    suspend fun update(beer: BeerEntity)

    @Delete
    suspend fun delete(beer: BeerEntity)
}

@Dao
interface IngredientDao {
    @Query("SELECT * FROM ingredients WHERE beerId = :beerId ORDER BY name COLLATE NOCASE ASC, id ASC")
    fun observeForBeer(beerId: Long): Flow<List<IngredientEntity>>

    @Query("SELECT * FROM ingredients ORDER BY name COLLATE NOCASE ASC, id ASC")
    fun observeAll(): Flow<List<IngredientEntity>>

    @Insert
    suspend fun insert(ingredient: IngredientEntity): Long

    @Update
    suspend fun update(ingredient: IngredientEntity)

    @Delete
    suspend fun delete(ingredient: IngredientEntity)
}

@Dao
interface ShoppingCheckDao {
    @Query("SELECT * FROM shopping_checks")
    fun observeAll(): Flow<List<ShoppingCheckEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun set(check: ShoppingCheckEntity)
}
