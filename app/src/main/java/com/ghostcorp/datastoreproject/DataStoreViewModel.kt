package com.ghostcorp.datastoreproject

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DataStoreViewModel(application: Application) : AndroidViewModel(application) {
    
    private val dataStoreManager = DataStoreManager(application)
    
    private val _savedValue = MutableStateFlow("")
    val savedValue: StateFlow<String> = _savedValue.asStateFlow()
    
    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    fun saveValue(key: String, value: String) {
        if (key.isEmpty() || value.isEmpty()) {
            _message.value = "Please enter both key and value"
            return
        }
        
        viewModelScope.launch {
            try {
                _isLoading.value = true
                dataStoreManager.saveString(key, value)
                _message.value = "Saved successfully!"
            } catch (e: Exception) {
                _message.value = "Failed to save: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun readValue(key: String) {
        if (key.isEmpty()) {
            _message.value = "Please enter a key to read"
            return
        }
        
        viewModelScope.launch {
            try {
                _isLoading.value = true
                dataStoreManager.getString(key).collect { value ->
                    _savedValue.value = value ?: "Key not found"
                    _message.value = "Read: ${_savedValue.value}"
                }
            } catch (e: Exception) {
                _message.value = "Failed to read: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun clearMessage() {
        _message.value = ""
    }
    
    fun clearSavedValue() {
        _savedValue.value = ""
    }
    
    // Example: Save different data types
    fun saveIntValue(key: String, value: Int) {
        viewModelScope.launch {
            try {
                dataStoreManager.saveInt(key, value)
                _message.value = "Integer saved successfully!"
            } catch (e: Exception) {
                _message.value = "Failed to save integer: ${e.message}"
            }
        }
    }
    
    fun saveBooleanValue(key: String, value: Boolean) {
        viewModelScope.launch {
            try {
                dataStoreManager.saveBoolean(key, value)
                _message.value = "Boolean saved successfully!"
            } catch (e: Exception) {
                _message.value = "Failed to save boolean: ${e.message}"
            }
        }
    }
    
    fun clearAllData() {
        viewModelScope.launch {
            try {
                dataStoreManager.clearAll()
                _message.value = "All data cleared successfully!"
                _savedValue.value = ""
            } catch (e: Exception) {
                _message.value = "Failed to clear data: ${e.message}"
            }
        }
    }
}
