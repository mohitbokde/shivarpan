package com.mohit.shivarpan.core

import android.content.Context

/** फ़ोन में ही रखी जाने वाली छोटी सेटिंग्स (कोई निजी जानकारी नहीं)। */
class LocalPrefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("shivarpan_prefs", Context.MODE_PRIVATE)

    var cityId: String
        get() = sp.getString("city", "delhi") ?: "delhi"
        set(v) { sp.edit().putString("city", v).apply() }

    var zodiac: String
        get() = sp.getString("zodiac", "") ?: ""
        set(v) { sp.edit().putString("zodiac", v).apply() }

    var notifDaily: Boolean
        get() = sp.getBoolean("n_daily", true)
        set(v) { sp.edit().putBoolean("n_daily", v).apply() }

    var notifFestival: Boolean
        get() = sp.getBoolean("n_festival", true)
        set(v) { sp.edit().putBoolean("n_festival", v).apply() }

    var notifGeneral: Boolean
        get() = sp.getBoolean("n_general", true)
        set(v) { sp.edit().putBoolean("n_general", v).apply() }
}
