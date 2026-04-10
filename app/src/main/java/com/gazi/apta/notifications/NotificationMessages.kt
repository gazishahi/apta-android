package com.gazi.apta.notifications

import com.gazi.apta.models.NotificationStyle
import com.gazi.apta.models.PrayerName
import java.time.LocalDate

object NotificationMessages {

    fun pick(prayer: PrayerName, date: LocalDate, style: NotificationStyle): String {
        if (style == NotificationStyle.SIMPLE) return "${prayer.displayName} time"
        val seed = date.toEpochDay() * 10 + prayer.ordinal
        val messages = funMessagesFor(prayer)
        return messages[(seed % messages.size).toInt()]
    }

    fun pickSuhoor(date: LocalDate, style: NotificationStyle, offsetMinutes: Int): String {
        if (style == NotificationStyle.SIMPLE) return "Suhoor — $offsetMinutes min until Fajr"
        val seed = date.toEpochDay() * 10 + 100L // offset ordinal space away from prayers
        val messages = suhoorMessages()
        return messages[(seed % messages.size).toInt()]
    }

    fun pickIftar(date: LocalDate, style: NotificationStyle): String {
        if (style == NotificationStyle.SIMPLE) return "Iftar time — Maghrib"
        val seed = date.toEpochDay() * 10 + 101L
        val messages = iftarMessages()
        return messages[(seed % messages.size).toInt()]
    }

    private fun funMessagesFor(prayer: PrayerName): List<String> = when (prayer) {
        PrayerName.FAJR -> listOf(
            "Your bed is lying to you. Get up.",
            "Yes, it's early. Yes, it's worth it.",
            "Fajr alarm > regular alarm.",
            "The snooze button is not your friend right now.",
            "Technically you could sleep in. But you won't.",
            "4 AM you is stronger than 4 AM you thinks.",
            "Cold water, wudu, go.",
            "If you're reading this, you're already awake. Might as well.",
        )
        PrayerName.DHUHR -> listOf(
            "Lunch break? Prayer break.",
            "Step away from the screen.",
            "Your meeting can wait. This one can't.",
            "Dhuhr. Aka the midday reset button.",
            "Quick break from pretending to be productive.",
            "The sun is literally right above you. Take the hint.",
            "Lock in to prayer real quick.",
            "Sandwich after. Salah first.",
        )
        PrayerName.ASR -> listOf(
            "The 3 PM slump is real. Asr is realer.",
            "You forgot about Asr, didn't you? It's okay, that's why I'm here.",
            "This is your Asr reminder before you get busy and forget.",
            "Between Dhuhr and Maghrib there's this one. Don't skip it.",
            "Your phone just reminded you to pray. What a time to be alive.",
            "Yes, again. That's kind of the whole point.",
            "Allah loves you and so do I. Now, go pray.",
        )
        PrayerName.MAGHRIB -> listOf(
            "Sun's gone. You know the drill.",
            "Golden hour is over. Maghrib hour begins.",
            "The sky is doing its thing. You do yours.",
            "You know what's nicer than the sunset? Maghrib. Now go.",
            "Day shift is over. Pray and clock out.",
            "Maghrib waits for no one. Literally, it's a short window.",
            "The sky turned orange for you. Least you can do.",
            "Instagram sunset pic can wait."
        )
        PrayerName.ISHA -> listOf(
            "Last one of the day. You got this.",
            "One more and you're done. For today, at least.",
            "The day's closing credits. Pray through them.",
            "Don't fall asleep before this one. I'm watching.",
            "The night is dark, but Isha brings light.",
            "You must be so eepy. That's great. But go pray first.",
            "Last one and then a night of Tahajjud and dhikr!",
            "The pillow will wait three more minutes."
        )
        PrayerName.ISHRAQ -> listOf(
            "Sunrise was 15 minutes ago. Ishraq time.",
            "Recommended prayer, major rewards.",
            "Two rakat sunnah after sunrise.",
            "Beautiful time for prayer.",
            "Blessed time to remember Allah.",
            "The sun's up. Time to pray.",
            "Quick prayer, big reward.",
        )
        else -> listOf("${prayer.displayName} time")
    }

    private fun suhoorMessages() = listOf(
        "Alright, stop eating now.",
        "Last bite. I mean it.",
        "Chug that water like your life depends on it. Because your afternoon does.",
        "Look at you taking that last bite. Stop.",
        "Eat something. Anything. You'll thank yourself at 2 PM.",
        "Fajr is coming and it's bringing a long day with it. Fuel up.",
    )

    private fun iftarMessages() = listOf(
        "Go eat. You've earned it.",
        "Oily food: coming soon to an iftar near you.",
        "Om nom nom.",
        "The longest day of your life is over. Again. Tomorrow, you do it again.",
        "Date first. Then everything else. You know the order.",
        "Your stomach has been filing complaints all day. Time to respond.",
        "Iftar time. Try not to eat everything in the first 3 minutes.",
        "You survived. Reward yourself. Responsibly.",
        "The samosas have been waiting for you.",
        "Breaking our fast at the Yemeni coffee shop, are we?",
    )
}
