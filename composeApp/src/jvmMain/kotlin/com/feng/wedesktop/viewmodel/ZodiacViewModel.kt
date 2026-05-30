package com.feng.wedesktop.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.feng.wedesktop.model.FortuneType
import com.feng.wedesktop.model.Zodiac
import com.feng.wedesktop.model.ZodiacFortune
import com.feng.wedesktop.repository.ZodiacRepository

class ZodiacViewModel {

    var selectedZodiac by mutableStateOf<Zodiac?>(null)
        private set

    var selectedType by mutableStateOf(FortuneType.DAILY)
        private set

    var fortune by mutableStateOf<ZodiacFortune?>(null)
        private set

    // 生日输入
    var birthMonth by mutableStateOf("")
        private set

    var birthDay by mutableStateOf("")
        private set

    fun selectZodiac(zodiac: Zodiac) {
        selectedZodiac = zodiac
        refreshFortune()
    }

    fun selectType(type: FortuneType) {
        selectedType = type
        refreshFortune()
    }

    fun updateBirthMonth(v: String) { birthMonth = v.filter { it.isDigit() }.take(2) }
    fun updateBirthDay(v: String) { birthDay = v.filter { it.isDigit() }.take(2) }

    fun detectFromBirthday() {
        val m = birthMonth.toIntOrNull() ?: return
        val d = birthDay.toIntOrNull() ?: return
        if (m in 1..12 && d in 1..31) {
            selectedZodiac = Zodiac.fromBirthday(m, d)
            refreshFortune()
        }
    }

    private fun refreshFortune() {
        val z = selectedZodiac ?: return
        fortune = ZodiacRepository.getFortune(z, selectedType)
    }
}
