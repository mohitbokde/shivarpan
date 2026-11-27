package com.mohit.shivarpan.core

import androidx.annotation.StringRes
import com.mohit.shivarpan.R

/** चुनने योग्य आराध्य। id वही है जो Firestore की deities/temples में deityId के रूप में इस्तेमाल होता है। */
data class Aaradhya(
    val id: String,
    @StringRes val name: Int,
    val symbol: String,
    @StringRes val greeting: Int
)

object AaradhyaList {
    val all = listOf(
        Aaradhya("mahadev", R.string.aar_mahadev, "🔱", R.string.greet_mahadev),
        Aaradhya("durga", R.string.aar_durga, "🌺", R.string.greet_durga),
        Aaradhya("vishnu", R.string.aar_vishnu, "🐚", R.string.greet_vishnu),
        Aaradhya("ram", R.string.aar_ram, "🏹", R.string.greet_ram),
        Aaradhya("krishna", R.string.aar_krishna, "🦚", R.string.greet_krishna),
        Aaradhya("hanuman", R.string.aar_hanuman, "🚩", R.string.greet_hanuman),
        Aaradhya("kalbhairav", R.string.aar_kalbhairav, "🌑", R.string.greet_kalbhairav),
        Aaradhya("lalita", R.string.aar_lalita, "🪷", R.string.greet_lalita),
        Aaradhya("dashamahavidya", R.string.aar_dashamahavidya, "ॐ", R.string.greet_dashamahavidya),
        Aaradhya("other", R.string.aar_other, "🙏", R.string.greet_other)
    )

    fun byId(id: String): Aaradhya = all.firstOrNull { it.id == id } ?: all.last()
}

/** भजन की श्रेणियाँ (video.category के मान)। */
data class BhajanCategory(val id: String, @StringRes val name: Int)

object BhajanCategories {
    val all = listOf(
        BhajanCategory("shiv", R.string.bh_shiv),
        BhajanCategory("devi", R.string.bh_devi),
        BhajanCategory("ram", R.string.bh_ram),
        BhajanCategory("hanuman", R.string.bh_hanuman),
        BhajanCategory("krishna", R.string.bh_krishna),
        BhajanCategory("other", R.string.bh_other)
    )
}

/** किताबों की श्रेणियाँ। */
data class BookCategory(val id: String, @StringRes val name: Int)

object BookCategories {
    val all = listOf(
        BookCategory("ved", R.string.bk_ved),
        BookCategory("upanishad", R.string.bk_upanishad),
        BookCategory("puran", R.string.bk_puran),
        BookCategory("shiv", R.string.bk_shiv),
        BookCategory("devi", R.string.bk_devi),
        BookCategory("ramayan", R.string.bk_ramayan),
        BookCategory("mahabharat", R.string.bk_mahabharat),
        BookCategory("sanskriti", R.string.bk_sanskriti),
        BookCategory("katha", R.string.bk_katha),
        BookCategory("gyan", R.string.bk_gyan),
        BookCategory("other", R.string.bk_other)
    )
}

/** 12 राशियाँ (id अंग्रेज़ी में, Firestore के rashifal दस्तावेज़ों में इसी का इस्तेमाल होता है)। */
data class Zodiac(val id: String, @StringRes val name: Int)

object Zodiacs {
    val all = listOf(
        Zodiac("mesh", R.string.z_mesh), Zodiac("vrishabh", R.string.z_vrishabh),
        Zodiac("mithun", R.string.z_mithun), Zodiac("kark", R.string.z_kark),
        Zodiac("singh", R.string.z_singh), Zodiac("kanya", R.string.z_kanya),
        Zodiac("tula", R.string.z_tula), Zodiac("vrishchik", R.string.z_vrishchik),
        Zodiac("dhanu", R.string.z_dhanu), Zodiac("makar", R.string.z_makar),
        Zodiac("kumbh", R.string.z_kumbh), Zodiac("meen", R.string.z_meen)
    )
}

/** देवता-संग्रह के समूह और उनका क्रम। */
data class DeityGroup(val id: String, @StringRes val title: Int)

object DeityGroups {
    val all = listOf(
        DeityGroup("mukhya", R.string.dg_mukhya),
        DeityGroup("rudravatar", R.string.dg_rudravatar),
        DeityGroup("vishnu_avatar", R.string.dg_vishnu_avatar),
        DeityGroup("bhairav", R.string.dg_bhairav),
        DeityGroup("mahavidya", R.string.dg_mahavidya),
        DeityGroup("durga_roop", R.string.dg_durga_roop),
        DeityGroup("anya", R.string.dg_anya)
    )
}
