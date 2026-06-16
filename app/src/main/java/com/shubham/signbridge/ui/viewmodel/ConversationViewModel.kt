package com.shubham.signbridge.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

// One line in the conversation
data class ConversationMessage(
    val text: String,
    val fromSigner: Boolean   // true = signed (camera), false = spoken (voice)
)

private val android.content.Context.dataStore by preferencesDataStore(name = "signbridge_convo")
private val CONVO_KEY = stringPreferencesKey("messages")

class ConversationViewModel(app: Application) : AndroidViewModel(app) {

    val messages = mutableStateListOf<ConversationMessage>()

    init {
        load()
    }

    fun addSignedText(text: String) {
        if (text.isBlank()) return
        messages.add(ConversationMessage(text, fromSigner = true))
        save()
    }

    fun addSpokenText(text: String) {
        if (text.isBlank()) return
        messages.add(ConversationMessage(text, fromSigner = false))
        save()
    }

    fun clear() {
        messages.clear()
        save()
    }

    private fun save() {
        val arr = JSONArray()
        messages.forEach {
            val o = JSONObject()
            o.put("text", it.text)
            o.put("fromSigner", it.fromSigner)
            arr.put(o)
        }
        val json = arr.toString()
        viewModelScope.launch {
            getApplication<Application>().dataStore.edit { prefs ->
                prefs[CONVO_KEY] = json
            }
        }
    }

    private fun load() {
        viewModelScope.launch {
            val prefs = getApplication<Application>().dataStore.data.first()
            val json = prefs[CONVO_KEY] ?: return@launch
            val arr = JSONArray(json)
            val loaded = mutableListOf<ConversationMessage>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                loaded.add(
                    ConversationMessage(
                        text = o.getString("text"),
                        fromSigner = o.getBoolean("fromSigner")
                    )
                )
            }
            messages.clear()
            messages.addAll(loaded)
        }
    }
}