package com.chandilab.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.chandilab.app.domain.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "chandilab_settings")

class SettingsStore(private val context: Context) {
    private object Keys {
        val LAB_NAME = stringPreferencesKey("lab_name")
        val OWNER_NAME = stringPreferencesKey("owner_name")
        val PHONE = stringPreferencesKey("phone")
        val ADDRESS = stringPreferencesKey("address")
        val LOGO_PATH = stringPreferencesKey("logo_path")
        val DEFAULT_SIKAA = doublePreferencesKey("default_sikaa")
        val DEFAULT_KEPT_TEST_ONLY_G = doublePreferencesKey("default_kept_test_only_g")
        val DEFAULT_KEPT_WITH_CERT_G = doublePreferencesKey("default_kept_with_cert_g")
        val DEFAULT_FEE = doublePreferencesKey("default_fee")
        val DEFAULT_SAMPLE_G = doublePreferencesKey("default_sample_g")
        val SILVER_RATE = doublePreferencesKey("silver_rate")
        val SILVER_RATE_UPDATED = longPreferencesKey("silver_rate_updated")
        val MONTHLY_SAMPLE_TARGET = intPreferencesKey("monthly_sample_target")
        val MONTHLY_REVENUE_TARGET = doublePreferencesKey("monthly_revenue_target")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val HIDE_FINANCIALS = booleanPreferencesKey("hide_financials")
        val EARCONS_ENABLED = booleanPreferencesKey("earcons_enabled")
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val SEED_INITIALIZED = booleanPreferencesKey("seed_initialized")
        val NEXT_CERTIFICATE_NO = intPreferencesKey("next_certificate_no")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            labName = prefs[Keys.LAB_NAME] ?: "ChandiLab Silver Testing",
            ownerName = prefs[Keys.OWNER_NAME] ?: "Lab Owner",
            phone = prefs[Keys.PHONE] ?: "",
            address = prefs[Keys.ADDRESS] ?: "",
            logoPath = prefs[Keys.LOGO_PATH] ?: "",
            defaultSikaa = prefs[Keys.DEFAULT_SIKAA] ?: 100.0,
            defaultKeptTestOnlyG = prefs[Keys.DEFAULT_KEPT_TEST_ONLY_G] ?: 2.5,
            defaultKeptWithCertG = prefs[Keys.DEFAULT_KEPT_WITH_CERT_G] ?: 4.5,
            defaultTestingFee = prefs[Keys.DEFAULT_FEE] ?: 0.0,
            defaultSampleWeightG = prefs[Keys.DEFAULT_SAMPLE_G] ?: 1.0,
            silverRatePerGram = prefs[Keys.SILVER_RATE] ?: 98.50,
            silverRateUpdatedAt = prefs[Keys.SILVER_RATE_UPDATED] ?: System.currentTimeMillis(),
            monthlySampleTarget = prefs[Keys.MONTHLY_SAMPLE_TARGET] ?: 150,
            monthlyRevenueTarget = prefs[Keys.MONTHLY_REVENUE_TARGET] ?: 25000.0,
            isDarkTheme = prefs[Keys.DARK_THEME] ?: true,
            hideFinancials = prefs[Keys.HIDE_FINANCIALS] ?: false,
            earconsEnabled = prefs[Keys.EARCONS_ENABLED] ?: false,
            pinEnabled = prefs[Keys.PIN_ENABLED] ?: false,
            pinHash = prefs[Keys.PIN_HASH] ?: "",
            pinSalt = prefs[Keys.PIN_SALT] ?: "",
            seedInitialized = prefs[Keys.SEED_INITIALIZED] ?: false,
            nextCertificateNo = (prefs[Keys.NEXT_CERTIFICATE_NO] ?: 1000).coerceIn(1000, 9999)
        )
    }

    suspend fun getSnapshot(): AppSettings = settingsFlow.first()

    suspend fun updateLabProfile(name: String, owner: String, phone: String, address: String) {
        context.dataStore.edit {
            it[Keys.LAB_NAME] = name.trim()
            it[Keys.OWNER_NAME] = owner.trim()
            it[Keys.PHONE] = phone.trim()
            it[Keys.ADDRESS] = address.trim()
        }
    }

    suspend fun updateLogoPath(path: String) { context.dataStore.edit { it[Keys.LOGO_PATH] = path } }

    suspend fun updateLabDefaults(
        sikaa: Double,
        keptTestOnlyG: Double,
        keptWithCertG: Double,
        fee: Double,
        sampleWeightG: Double
    ) {
        context.dataStore.edit {
            it[Keys.DEFAULT_SIKAA] = sikaa.coerceAtLeast(0.01)
            it[Keys.DEFAULT_KEPT_TEST_ONLY_G] = keptTestOnlyG.coerceAtLeast(0.0)
            it[Keys.DEFAULT_KEPT_WITH_CERT_G] = keptWithCertG.coerceAtLeast(0.0)
            it[Keys.DEFAULT_FEE] = fee.coerceAtLeast(0.0)
            it[Keys.DEFAULT_SAMPLE_G] = sampleWeightG.coerceAtLeast(0.01)
        }
    }

    suspend fun updateSilverRate(ratePerGram: Double) {
        context.dataStore.edit {
            it[Keys.SILVER_RATE] = ratePerGram
            it[Keys.SILVER_RATE_UPDATED] = System.currentTimeMillis()
        }
    }

    suspend fun updateTargets(sampleTarget: Int, revenueTarget: Double) {
        context.dataStore.edit {
            it[Keys.MONTHLY_SAMPLE_TARGET] = sampleTarget.coerceAtLeast(1)
            it[Keys.MONTHLY_REVENUE_TARGET] = revenueTarget.coerceAtLeast(1.0)
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) { context.dataStore.edit { it[Keys.DARK_THEME] = isDark } }

    suspend fun setHideFinancials(hidden: Boolean) { context.dataStore.edit { it[Keys.HIDE_FINANCIALS] = hidden } }

    suspend fun setEarconsEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.EARCONS_ENABLED] = enabled } }

    suspend fun setPin(enabled: Boolean, rawPin: String? = null) {
        context.dataStore.edit {
            if (!enabled) {
                it[Keys.PIN_ENABLED] = false
                it[Keys.PIN_HASH] = ""
                it[Keys.PIN_SALT] = ""
            } else if (!rawPin.isNullOrBlank()) {
                val salt = generateSalt()
                it[Keys.PIN_SALT] = salt
                it[Keys.PIN_HASH] = hashPin(rawPin, salt)
                it[Keys.PIN_ENABLED] = true
            }
        }
    }

    suspend fun markSeedInitialized() { context.dataStore.edit { it[Keys.SEED_INITIALIZED] = true } }

    suspend fun setNextCertificateNo(value: Int) {
        context.dataStore.edit {
            it[Keys.NEXT_CERTIFICATE_NO] = value.coerceIn(1000, 9999)
        }
    }

    suspend fun restoreAll(settings: AppSettings) {
        context.dataStore.edit {
            it[Keys.LAB_NAME] = settings.labName
            it[Keys.OWNER_NAME] = settings.ownerName
            it[Keys.PHONE] = settings.phone
            it[Keys.ADDRESS] = settings.address
            it[Keys.LOGO_PATH] = settings.logoPath
            it[Keys.DEFAULT_SIKAA] = settings.defaultSikaa
            it[Keys.DEFAULT_KEPT_TEST_ONLY_G] = settings.defaultKeptTestOnlyG
            it[Keys.DEFAULT_KEPT_WITH_CERT_G] = settings.defaultKeptWithCertG
            it[Keys.DEFAULT_FEE] = settings.defaultTestingFee
            it[Keys.DEFAULT_SAMPLE_G] = settings.defaultSampleWeightG
            it[Keys.SILVER_RATE] = settings.silverRatePerGram
            it[Keys.SILVER_RATE_UPDATED] = settings.silverRateUpdatedAt
            it[Keys.MONTHLY_SAMPLE_TARGET] = settings.monthlySampleTarget
            it[Keys.MONTHLY_REVENUE_TARGET] = settings.monthlyRevenueTarget
            it[Keys.DARK_THEME] = settings.isDarkTheme
            it[Keys.HIDE_FINANCIALS] = settings.hideFinancials
            it[Keys.EARCONS_ENABLED] = settings.earconsEnabled
            it[Keys.PIN_ENABLED] = settings.pinEnabled
            it[Keys.PIN_HASH] = settings.pinHash
            it[Keys.PIN_SALT] = settings.pinSalt
            it[Keys.SEED_INITIALIZED] = true
            it[Keys.NEXT_CERTIFICATE_NO] = settings.nextCertificateNo.coerceIn(1000, 9999)
        }
    }

    fun verifyPin(rawPin: String, salt: String, expectedHash: String): Boolean =
        salt.isNotBlank() && expectedHash.isNotBlank() && hashPin(rawPin, salt) == expectedHash

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hashPin(pin: String, salt: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest("$salt:$pin".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
