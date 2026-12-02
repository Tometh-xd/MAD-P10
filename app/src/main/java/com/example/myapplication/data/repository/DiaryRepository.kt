package com.example.myapplication.data.repository

import com.example.myapplication.data.local.DiaryStorage
import com.example.myapplication.data.model.DiaryEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class DiaryRepository(private val storage: DiaryStorage) {

    private val _allEntries = MutableStateFlow<List<DiaryEntry>>(emptyList())
    val allEntries: StateFlow<List<DiaryEntry>> = _allEntries.asStateFlow()

    suspend fun loadEntries() = withContext(Dispatchers.IO) {
        val entries = storage.getEntries()
        _allEntries.value = entries
    }

    suspend fun addEntry(entry: DiaryEntry) = withContext(Dispatchers.IO) {
        val current = _allEntries.value.toMutableList()
        current.add(0, entry)
        _allEntries.value = current
        storage.saveList(current)
    }

    suspend fun updateEntry(entry: DiaryEntry) = withContext(Dispatchers.IO) {
        val current = _allEntries.value.toMutableList()
        val index = current.indexOfFirst { it.id == entry.id }
        if (index != -1) {
            current[index] = entry
            _allEntries.value = current
            storage.saveList(current)
        }
    }

    suspend fun deleteEntry(entry: DiaryEntry) = withContext(Dispatchers.IO) {
        val current = _allEntries.value.filter { it.id != entry.id }
        _allEntries.value = current
        storage.saveList(current)
    }
}
