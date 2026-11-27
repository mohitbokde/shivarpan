package com.mohit.shivarpan.ui.nav

import android.net.Uri

object Routes {
    const val SPLASH = "splash"
    const val SETUP = "setup"
    const val LOGIN = "login"
    const val ONBOARD = "onboard"
    const val MAIN = "main"

    const val DAILY = "daily"
    const val RASHIFAL = "rashifal"
    const val DEITIES = "deities"
    const val DEITY = "deity/{id}"
    const val DARSHAN = "darshan?deity={deity}"
    const val TEMPLE = "temple/{id}"
    const val BHAJAN = "bhajan"
    const val VIDEO = "video?id={id}&title={title}&type={type}"
    const val BOOKS = "books"
    const val READER = "reader/{id}"
    const val QUIZZES = "quizzes"
    const val QUIZ = "quiz/{id}"
    const val HISTORY = "history?uid={uid}&label={label}"
    const val CHANGE_DEITY = "change_deity"

    const val ADMIN = "admin"
    const val ADMIN_USERS = "admin_users"
    const val ADMIN_LIST = "admin_list/{path}"
    const val ADMIN_EDIT = "admin_edit/{path}?id={id}"

    fun deity(id: String) = "deity/$id"
    fun darshan(deityId: String = "") = "darshan?deity=${Uri.encode(deityId)}"
    fun temple(id: String) = "temple/$id"
    fun video(id: String, title: String, type: String) =
        "video?id=${Uri.encode(id)}&title=${Uri.encode(title)}&type=${Uri.encode(type)}"
    fun reader(id: String) = "reader/$id"
    fun quiz(id: String) = "quiz/$id"
    fun history(uid: String = "", label: String = "") =
        "history?uid=${Uri.encode(uid)}&label=${Uri.encode(label)}"
    fun adminList(path: String) = "admin_list/$path"
    fun adminEdit(path: String, id: String? = null) = "admin_edit/$path?id=${Uri.encode(id.orEmpty())}"

    /** सूचना के "route" शब्द से असली स्क्रीन का पता निकालता है। अनजान शब्द हो तो null। */
    fun fromNotice(route: String): String? = when (route) {
        "daily" -> DAILY
        "rashifal" -> RASHIFAL
        "quizzes" -> QUIZZES
        "books" -> BOOKS
        "bhajan" -> BHAJAN
        "darshan" -> darshan()
        else -> null
    }
}
