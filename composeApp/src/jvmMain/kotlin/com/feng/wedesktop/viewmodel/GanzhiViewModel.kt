package com.feng.wedesktop.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.feng.wedesktop.model.BaZi
import com.feng.wedesktop.model.GanzhiReading
import com.feng.wedesktop.model.WuxingCount
import com.feng.wedesktop.repository.GanzhiRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class GanzhiViewModel {

    private val scope = CoroutineScope(Dispatchers.Default)

    var birthYear by mutableStateOf("")
        private set
    var birthMonth by mutableStateOf("")
        private set
    var birthDay by mutableStateOf("")
        private set
    var birthHour by mutableStateOf("0")
        private set

    var currentReading by mutableStateOf<GanzhiReading?>(null)
        private set
    var history by mutableStateOf<List<GanzhiReading>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun updateBirthYear(v: String) { birthYear = v.filter { it.isDigit() }.take(4) }
    fun updateBirthMonth(v: String) { birthMonth = v.filter { it.isDigit() }.take(2) }
    fun updateBirthDay(v: String) { birthDay = v.filter { it.isDigit() }.take(2) }
    fun updateBirthHour(v: String) { birthHour = v.filter { it.isDigit() }.take(2) }

    fun calculate(userId: Int) {
        val y = birthYear.toIntOrNull()
        val m = birthMonth.toIntOrNull()
        val d = birthDay.toIntOrNull()
        val h = birthHour.toIntOrNull() ?: 0

        if (y == null || m == null || d == null || y < 1900 || y > 2100 || m !in 1..12 || d !in 1..31 || h !in 0..23) {
            errorMessage = "请输入有效的年(1900-2100)、月(1-12)、日(1-31)、时(0-23)"
            return
        }
        errorMessage = null
        isLoading = true

        scope.launch {
            val bazi = GanzhiRepository.calculate(y, m, d, h)
            val wuxing = GanzhiRepository.countWuxing(bazi)
            val fortune = GanzhiRepository.generateFortune(bazi, wuxing)
            val shengXiao = bazi.yearPillar.diZhi.shengXiao
            val reading = GanzhiReading(
                userId = userId,
                birthYear = y, birthMonth = m, birthDay = d, birthHour = h,
                bazi = bazi,
                wuxing = wuxing,
                shengXiao = shengXiao,
                fortuneSummary = fortune,
                createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            )
            val id = GanzhiRepository.saveReading(reading)
            currentReading = reading.copy(id = id)
            loadHistory(userId)
            isLoading = false
        }
    }

    fun loadHistory(userId: Int) {
        scope.launch {
            history = GanzhiRepository.getReadingsByUser(userId)
        }
    }

    fun clearError() { errorMessage = null }
}
