package com.braukalender.app.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [BeerEntity::class, IngredientEntity::class, ShoppingCheckEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun beerDao(): BeerDao
    abstract fun ingredientDao(): IngredientDao
    abstract fun shoppingCheckDao(): ShoppingCheckDao
}
