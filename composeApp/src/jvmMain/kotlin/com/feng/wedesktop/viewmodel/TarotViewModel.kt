package com.feng.wedesktop.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.feng.wedesktop.model.DrawnCard
import com.feng.wedesktop.model.SpreadType
import com.feng.wedesktop.model.TarotReading
import com.feng.wedesktop.repository.TarotRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TarotViewModel(val userId: Int) {

    var selectedSpread by mutableStateOf(SpreadType.SINGLE)
        private set

    var question by mutableStateOf("")
        private set

    var drawnCards by mutableStateOf<List<DrawnCard>>(emptyList())
        private set

    var history by mutableStateOf<List<TarotReading>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSaved by mutableStateOf(false)
        private set

    init {
        loadHistory()
    }

    fun selectSpread(spread: SpreadType) {
        selectedSpread = spread
        drawnCards = emptyList()
        isSaved = false
    }

    fun updateQuestion(q: String) {
        question = q
    }

    fun drawCards() {
        drawnCards = TarotRepository.drawCards(selectedSpread)
        isSaved = false
    }

    fun saveReading() {
        if (drawnCards.isEmpty() || isSaved) return
        CoroutineScope(Dispatchers.IO).launch {
            TarotRepository.saveReading(userId, selectedSpread, question, drawnCards)
            val updated = TarotRepository.getHistory(userId)
            withContext(Dispatchers.Main) {
                history = updated
                isSaved = true
            }
        }
    }

    fun loadHistory() {
        CoroutineScope(Dispatchers.IO).launch {
            isLoading = true
            val result = TarotRepository.getHistory(userId)
            withContext(Dispatchers.Main) {
                history = result
                isLoading = false
            }
        }
    }

    fun reset() {
        drawnCards = emptyList()
        question = ""
        isSaved = false
    }
}
