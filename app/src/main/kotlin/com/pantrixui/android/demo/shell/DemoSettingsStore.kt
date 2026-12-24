package com.pantrixui.android.demo.shell

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.pantrixui.android.demo.catalog.DemoLanguage

/**
 * Ayarların uygulama kapandıktan sonra da durduğu yer: tek bir satırlık kayıt ([record]).
 *
 * Etkinlik verir ([SharedPreferencesSettings]). Uygulamayı kendisi kuran bir test ya da önizleme vermez: hiçbir şey
 * okunmaz ve yazılmaz.
 */
interface DemoSettingsStore {
    /** En son yazılan kayıt, ya da hiç yazılmadıysa null. */
    fun read(): String?

    /** [record]'u öncekinin yerine yazar. */
    fun write(record: String)
}

/** Kaydı uygulamanın kendi `SharedPreferences` dosyasında tutar: uygulama silinince onunla gider. */
class SharedPreferencesSettings(context: Context) : DemoSettingsStore {
    private val preferences: SharedPreferences =
        context.applicationContext.getSharedPreferences(KEY, Context.MODE_PRIVATE)

    override fun read(): String? = preferences.getString(KEY, null)

    override fun write(record: String) = preferences.edit { putString(KEY, record) }

    private companion object {
        /** Dosyanın ve içindeki kaydın adı. */
        const val KEY = "demo_settings"
    }
}

/**
 * Bu ayarların kaydı: `ad=değer` çiftleri, aralarında noktalı virgül. Seçenekler sıralarıyla değil adlarıyla yazılır:
 * araya yeni bir seçenek girince eski bir kayıt başkasını göstermez.
 *
 * Dil yalnızca cihazın dili olan [system]'den başkaysa yazılır. Dilini hiç değiştirmemiş birinin uygulaması cihazın
 * dilini izlemeyi sürdürür: başka bir ayarını değiştirdiği için bugünkü dilinde kalmaz.
 */
internal fun DemoSettings.record(system: DemoLanguage): String = listOfNotNull(
    (LANGUAGE to language.name).takeIf { language != system },
    THEME to theme.name,
    TYPOGRAPHY to typography.name,
    DENSITY to density.name,
    RIGHT_TO_LEFT to rightToLeft.toString(),
    OWN_SNACKBAR_COLORS to ownSnackbarColors.toString(),
    DIAGNOSTICS to diagnostics.toString()
).joinToString(";") { (name, value) -> "$name=$value" }

/**
 * [record]'daki ayarlar. Kayıtta olmayan, ya da değeri okunamayan bir ayar uygulamanın açıldığı değerdedir: eski bir
 * sürümün kaydı, yeni bir sürümünki ve bozulmuş olan da açılır. Kayıt yoksa hepsi öyledir, dil [system].
 */
internal fun demoSettingsOf(
    record: String?,
    system: DemoLanguage
): DemoSettings {
    val values = record.orEmpty().split(';').associate { it.substringBefore('=') to it.substringAfter('=', "") }
    val usual = DemoSettings(language = system)
    return DemoSettings(
        language = values.choice(LANGUAGE) ?: usual.language,
        theme = values.choice(THEME) ?: usual.theme,
        typography = values.choice(TYPOGRAPHY) ?: usual.typography,
        density = values.choice(DENSITY) ?: usual.density,
        rightToLeft = values[RIGHT_TO_LEFT]?.toBooleanStrictOrNull() ?: usual.rightToLeft,
        ownSnackbarColors = values[OWN_SNACKBAR_COLORS]?.toBooleanStrictOrNull() ?: usual.ownSnackbarColors,
        diagnostics = values[DIAGNOSTICS]?.toBooleanStrictOrNull() ?: usual.diagnostics
    )
}

/** Kaydın [name]'i için yazdığı seçenek, ya da [T]'nin öyle bir seçeneği yoksa null. */
private inline fun <reified T : Enum<T>> Map<String, String>.choice(name: String): T? =
    enumValues<T>().firstOrNull { it.name == this[name] }

private const val LANGUAGE = "language"
private const val THEME = "theme"
private const val TYPOGRAPHY = "typography"
private const val DENSITY = "density"
private const val RIGHT_TO_LEFT = "rightToLeft"
private const val OWN_SNACKBAR_COLORS = "ownSnackbarColors"
private const val DIAGNOSTICS = "diagnostics"
