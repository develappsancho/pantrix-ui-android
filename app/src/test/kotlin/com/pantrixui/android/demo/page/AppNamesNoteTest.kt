package com.pantrixui.android.demo.page

import com.pantrixui.android.demo.catalog.AppName
import com.pantrixui.android.demo.catalog.Bilingual
import com.pantrixui.android.demo.catalog.DemoLanguage
import kotlin.test.Test
import kotlin.test.assertEquals

/** Kodun altındaki notun metni: adların demo'nun olduğunu söyler ve her birini ne olduğuyla sayar, iki dilde. */
class AppNamesNoteTest {
    @Test
    fun one_name_is_said_in_the_singular() {
        assertEquals(
            "Bu kodda demo'nun olan, kütüphanenin olmayan bir ad var; kendi uygulamanda yerine kendi kodun gelir:",
            appNamesNote(count = 1, language = DemoLanguage.Turkish)
        )
        assertEquals(
            "This code calls a name that is the demo's, not the library's; in your own app, your own code takes " +
                "its place:",
            appNamesNote(count = 1, language = DemoLanguage.English)
        )
    }

    @Test
    fun more_names_are_said_in_the_plural() {
        assertEquals(
            "Bu kodda demo'nun olan, kütüphanenin olmayan adlar var; kendi uygulamanda yerlerine kendi kodun gelir:",
            appNamesNote(count = 2, language = DemoLanguage.Turkish)
        )
        assertEquals(
            "This code calls names that are the demo's, not the library's; in your own app, your own code takes " +
                "their place:",
            appNamesNote(count = 3, language = DemoLanguage.English)
        )
    }

    /** Bir adın satırı adı kod olarak yazar ve yanına uygulamanın onun için söylediğini koyar, o dilde. */
    @Test
    fun a_name_s_line_is_its_name_as_code_and_what_the_app_says_of_it() {
        val own = AppName("ownColors", Bilingual(tr = "Uygulamanın kendi rengi.", en = "The app's own colour."))
        assertEquals("`ownColors`: Uygulamanın kendi rengi.", appNameLine(own, DemoLanguage.Turkish))
        assertEquals("`ownColors`: The app's own colour.", appNameLine(own, DemoLanguage.English))
        // Açıklaması olmayan bir adın satırı yalnızca adıdır.
        assertEquals("`Poppins`", appNameLine(AppName("Poppins"), DemoLanguage.Turkish))
    }
}
