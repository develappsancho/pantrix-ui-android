package com.pantrixui.android.demo

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pantrixui.android.demo.navigation.DemoLinks
import com.pantrixui.android.demo.shell.SharedPreferencesSettings
import com.pantrixui.android.demo.shell.rememberDemoSettings

/**
 * Örnek uygulamanın tek etkinliği: kenardan kenara çizilen bir pencerede [App].
 *
 * Bir sayfanın bağlantısı, `pantrixui-android://page/<anahtar>`, etkinliği açar ya da açık olana gelir
 * ([DemoLinks]): uygulama o sayfayı gösterir. Etkinlik tektir (`singleTask`): ikinci bir bağlantı yeni bir etkinlik
 * kurmaz, [onNewIntent] ile açık olana gelir. Ekran dönünce ya da pencere boyu değişince etkinlik yeniden kurulmaz
 * (manifestteki `configChanges`): Compose yeni boyutla yeniden çizer ve sayfaların durumu yerinde kalır.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Kaydedilmiş bir durumdan dönen etkinlik, onu açan bağlantının sayfasını yığınıyla birlikte zaten taşır.
        if (savedInstanceState == null) intent.dataString?.let(DemoLinks::open)
        val store = SharedPreferencesSettings(this)
        setContent { App(rememberDemoSettings(store)) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.dataString?.let(DemoLinks::open)
    }
}
