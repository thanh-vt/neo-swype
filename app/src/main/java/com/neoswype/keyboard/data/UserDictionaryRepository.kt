package com.neoswype.keyboard.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

enum class AddWordResult {
    ADDED,
    ALREADY_IN_PERSONAL_DICTIONARY,
    ALREADY_IN_SYSTEM_DICTIONARY,
    INVALID
}

class UserDictionaryRepository(context: Context) {

    private val lock = Any()
    private val storageFile = File(context.filesDir, "personal_dictionary.txt")
    private val _words = MutableStateFlow<List<String>>(emptyList())
    val words: StateFlow<List<String>> = _words.asStateFlow()

    init {
        loadFromDisk()
    }

    private fun loadFromDisk() {
        synchronized(lock) {
            if (!storageFile.exists()) {
                _words.value = emptyList()
                return
            }
            val loaded = runCatching {
                storageFile.readLines(Charsets.UTF_8)
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinctBy { it.lowercase() }
                    .sortedWith(String.CASE_INSENSITIVE_ORDER)
            }.getOrDefault(emptyList())
            _words.value = loaded
        }
    }

    private fun saveToDiskLocked(list: List<String>) {
        val temp = File(storageFile.parentFile, "${storageFile.name}.tmp")
        temp.writeText(list.joinToString("\n"), Charsets.UTF_8)
        if (!temp.renameTo(storageFile)) {
            storageFile.writeText(list.joinToString("\n"), Charsets.UTF_8)
            temp.delete()
        }
    }

    fun contains(word: String): Boolean {
        val clean = word.trim()
        if (clean.isEmpty()) return false
        return _words.value.any { it.equals(clean, ignoreCase = true) }
    }

    fun addWord(rawWord: String, existsInSystemDict: (String) -> Boolean = { false }): AddWordResult {
        val clean = rawWord.trim()
        if (clean.isEmpty() || clean.length > 32 || clean.any { it.isWhitespace() }) {
            return AddWordResult.INVALID
        }
        synchronized(lock) {
            val current = _words.value
            if (current.any { it.equals(clean, ignoreCase = true) }) {
                return AddWordResult.ALREADY_IN_PERSONAL_DICTIONARY
            }
            if (existsInSystemDict(clean)) {
                return AddWordResult.ALREADY_IN_SYSTEM_DICTIONARY
            }
            val updated = (current + clean).sortedWith(String.CASE_INSENSITIVE_ORDER)
            saveToDiskLocked(updated)
            _words.value = updated
            return AddWordResult.ADDED
        }
    }

    fun replaceWord(
        originalWord: String,
        newRawWord: String,
        existsInSystemDict: (String) -> Boolean = { false }
    ): AddWordResult {
        val clean = newRawWord.trim()
        if (clean.isEmpty() || clean.length > 32 || clean.any { it.isWhitespace() }) {
            return AddWordResult.INVALID
        }
        synchronized(lock) {
            val current = _words.value
            val withoutOld = current.filterNot { it.equals(originalWord, ignoreCase = true) }
            if (withoutOld.any { it.equals(clean, ignoreCase = true) }) {
                return AddWordResult.ALREADY_IN_PERSONAL_DICTIONARY
            }
            if (existsInSystemDict(clean)) {
                return AddWordResult.ALREADY_IN_SYSTEM_DICTIONARY
            }
            val updated = (withoutOld + clean).sortedWith(String.CASE_INSENSITIVE_ORDER)
            saveToDiskLocked(updated)
            _words.value = updated
            return AddWordResult.ADDED
        }
    }

    fun deleteWords(targets: Collection<String>) {
        if (targets.isEmpty()) return
        val lowerTargets = targets.map { it.lowercase() }.toSet()
        synchronized(lock) {
            val updated = _words.value.filterNot { it.lowercase() in lowerTargets }
            saveToDiskLocked(updated)
            _words.value = updated
        }
    }

    fun clearAll() {
        synchronized(lock) {
            saveToDiskLocked(emptyList())
            _words.value = emptyList()
        }
    }
}
