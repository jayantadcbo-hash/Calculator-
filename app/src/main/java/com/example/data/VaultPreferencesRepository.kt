package com.example.data

import android.content.Context
import android.content.SharedPreferences

class VaultPreferencesRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("smart_calculator_vault_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PIN = "secret_pin"
        private const val KEY_IS_PIN_SET = "is_pin_set"
        private const val KEY_SECURITY_QUESTION = "security_question"
        private const val KEY_SECURITY_ANSWER = "security_answer"
        private const val KEY_VIBRATION = "vibration_enabled"
        private const val KEY_STEALTH_MODE = "stealth_mode"
        private const val DEFAULT_PIN = "1234"
    }

    fun getPin(): String {
        return prefs.getString(KEY_PIN, DEFAULT_PIN) ?: DEFAULT_PIN
    }

    fun setPin(newPin: String) {
        prefs.edit()
            .putString(KEY_PIN, newPin)
            .putBoolean(KEY_IS_PIN_SET, true)
            .apply()
    }

    fun isPinSet(): Boolean {
        return prefs.getBoolean(KEY_IS_PIN_SET, false)
    }

    fun verifyPin(inputPin: String): Boolean {
        val currentPin = getPin()
        return inputPin == currentPin
    }

    fun setSecurityQuestion(question: String, answer: String) {
        prefs.edit()
            .putString(KEY_SECURITY_QUESTION, question)
            .putString(KEY_SECURITY_ANSWER, answer.trim().lowercase())
            .apply()
    }

    fun getSecurityQuestion(): String {
        return prefs.getString(KEY_SECURITY_QUESTION, "What is your default PIN?") ?: "What is your default PIN?"
    }

    fun verifySecurityAnswer(answer: String): Boolean {
        val storedAnswer = prefs.getString(KEY_SECURITY_ANSWER, "1234")?.trim()?.lowercase() ?: "1234"
        return answer.trim().lowercase() == storedAnswer
    }

    fun isVibrationEnabled(): Boolean {
        return prefs.getBoolean(KEY_VIBRATION, true)
    }

    fun setVibrationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VIBRATION, enabled).apply()
    }

    fun isStealthModeEnabled(): Boolean {
        return prefs.getBoolean(KEY_STEALTH_MODE, false)
    }

    fun setStealthModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_STEALTH_MODE, enabled).apply()
    }
}
