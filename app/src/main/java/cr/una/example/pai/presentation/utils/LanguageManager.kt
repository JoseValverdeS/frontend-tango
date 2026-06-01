package cr.una.example.pai.presentation.utils

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.*

val Context.dataStore by preferencesDataStore("settings")
private val LANGUAGE_KEY = stringPreferencesKey("language_preference")

suspend fun saveLanguageToDataStore(context: Context, language: String) {
    context.dataStore.edit { preferences ->
        preferences[LANGUAGE_KEY] = language
    }
}

suspend fun loadLanguageFromDataStore(context: Context): String {
    val preferences = context.dataStore.data.map { it[LANGUAGE_KEY] ?: Locale.getDefault().language }
    return preferences.first()
}

@Composable
fun rememberCurrentLanguage(): MutableState<String> {
    val context = LocalContext.current
    val languageState = remember { mutableStateOf(Locale.getDefault().language) }

    LaunchedEffect(Unit) {
        languageState.value = loadLanguageFromDataStore(context)
    }

    return languageState
}

@Composable
fun LocalizedContext(language: String, content: @Composable (Context) -> Unit) {
    val context = LocalContext.current
    val updatedContext = remember(language) {
        val locale = Locale(language)
        Locale.setDefault(locale)
        val config = context.resources.configuration
        config.setLocale(locale)
        context.createConfigurationContext(config)
    }
    content(updatedContext)
}
