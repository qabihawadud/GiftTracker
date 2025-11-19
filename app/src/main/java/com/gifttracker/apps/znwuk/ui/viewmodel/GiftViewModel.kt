package com.gifttracker.apps.znwuk.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gifttracker.apps.znwuk.data.model.Gift
import com.gifttracker.apps.znwuk.data.model.WishlistItem
import com.gifttracker.apps.znwuk.data.repository.GiftRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GiftViewModel(private val repository: GiftRepository) : ViewModel() {
    val gifts = repository.getAllGifts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )
    
    val wishlistItems = repository.getAllWishlistItems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )
    
    fun insertGift(gift: Gift) {
        viewModelScope.launch {
            repository.insertGift(gift)
        }
    }
    
    fun updateGift(gift: Gift) {
        viewModelScope.launch {
            repository.updateGift(gift)
        }
    }
    
    fun deleteGift(gift: Gift) {
        viewModelScope.launch {
            repository.deleteGift(gift)
        }
    }
    
    suspend fun getGiftById(id: Long): Gift? {
        return repository.getGiftById(id)
    }
    
    fun insertWishlistItem(item: WishlistItem) {
        viewModelScope.launch {
            repository.insertWishlistItem(item)
        }
    }
    
    fun updateWishlistItem(item: WishlistItem) {
        viewModelScope.launch {
            repository.updateWishlistItem(item)
        }
    }
    
    fun deleteWishlistItem(item: WishlistItem) {
        viewModelScope.launch {
            repository.deleteWishlistItem(item)
        }
    }
    
    suspend fun getWishlistItemById(id: Long): WishlistItem? {
        return repository.getWishlistItemById(id)
    }
    
    fun deleteAllData() {
        viewModelScope.launch {
            repository.deleteAllGifts()
            repository.deleteAllWishlistItems()
        }
    }
    
    fun toggleWishlistItemReceived(item: WishlistItem) {
        viewModelScope.launch {
            val updatedItem = item.copy(isReceived = !item.isReceived)
            repository.updateWishlistItem(updatedItem)
        }
    }
}

class GiftViewModelFactory(private val repository: GiftRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GiftViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GiftViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

