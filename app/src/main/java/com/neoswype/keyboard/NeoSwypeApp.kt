package com.neoswype.keyboard

import android.app.Application
import com.neoswype.keyboard.data.SettingsRepository
import com.neoswype.keyboard.data.UserDictionaryRepository
import com.neoswype.keyboard.engine.SwipeDictionaryEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NeoSwypeApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var userDictionaryRepository: UserDictionaryRepository
        private set
    lateinit var dictionaryEngine: SwipeDictionaryEngine
        private set

    override fun onCreate() {
        super.onCreate()
        settingsRepository = SettingsRepository(this)
        userDictionaryRepository = UserDictionaryRepository(this)
        dictionaryEngine = SwipeDictionaryEngine()

        // Keep dictionary engine synchronized with personal dictionary changes
        appScope.launch {
            userDictionaryRepository.words.collect { words ->
                dictionaryEngine.updatePersonalWords(words)
            }
        }
    }
}
