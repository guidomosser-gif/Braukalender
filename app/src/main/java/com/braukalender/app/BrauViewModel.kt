package com.braukalender.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.braukalender.app.data.BeerEntity
import com.braukalender.app.data.IngredientEntity
import com.braukalender.app.data.ShoppingCheckEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class BrauViewModel(application: Application) : AndroidViewModel(application) {

    private val db = (application as BrauApplication).database

    val beers: Flow<List<BeerEntity>> = db.beerDao().observeAll()

    fun observeBeer(id: Long): Flow<BeerEntity?> = db.beerDao().observeById(id)

    fun observeIngredients(beerId: Long): Flow<List<IngredientEntity>> =
        db.ingredientDao().observeForBeer(beerId)

    val allIngredients: Flow<List<IngredientEntity>> = db.ingredientDao().observeAll()

    val shoppingChecks: Flow<List<ShoppingCheckEntity>> = db.shoppingCheckDao().observeAll()

    fun addBeer(onCreated: (Long) -> Unit) = viewModelScope.launch {
        val id = db.beerDao().insert(BeerEntity(name = "Neuer Sud"))
        onCreated(id)
    }

    fun updateBeer(beer: BeerEntity) = viewModelScope.launch {
        db.beerDao().update(beer)
    }

    fun deleteBeer(beer: BeerEntity) = viewModelScope.launch {
        db.beerDao().delete(beer)
    }

    fun addIngredient(beerId: Long) = viewModelScope.launch {
        db.ingredientDao().insert(IngredientEntity(beerId = beerId, name = "", quantity = 0.0, unit = ""))
    }

    fun updateIngredient(ingredient: IngredientEntity) = viewModelScope.launch {
        db.ingredientDao().update(ingredient)
    }

    fun deleteIngredient(ingredient: IngredientEntity) = viewModelScope.launch {
        db.ingredientDao().delete(ingredient)
    }

    fun setShoppingChecked(key: String, checked: Boolean) = viewModelScope.launch {
        db.shoppingCheckDao().set(ShoppingCheckEntity(key = key, checked = checked))
    }
}
