package com.braukalender.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "beers")
data class BeerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String = "",
    val brewDateEpochDay: Long = LocalDate.now().toEpochDay(),
    val mainFermentationWeeks: Double = 2.0,
    val correctionDays: Double = 0.0,
    val roomMaturationWeeks: Double = 2.0,
    val fridgeMaturationWeeks: Double = 5.0,
    val originalGravityBrix: Double = 0.0,
    val targetBrix: Double = 0.0,
    val currentBrix: Double? = null,
    val check1Brix: Double? = null,
    val check2Brix: Double? = null,
    val check3Brix: Double? = null,
    val notes: String = ""
)

@Entity(tableName = "ingredients")
data class IngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val beerId: Long,
    val name: String = "",
    val quantity: Double = 0.0,
    val unit: String = ""
)

@Entity(tableName = "shopping_checks")
data class ShoppingCheckEntity(
    @PrimaryKey val key: String,
    val checked: Boolean = false
)
