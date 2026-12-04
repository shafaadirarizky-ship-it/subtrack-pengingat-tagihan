package com.example.langganandigitaldanpengingattagihan.util

import android.content.Context
import com.example.langganandigitaldanpengingattagihan.R

object AvatarHelper {

    private const val PREFS_NAME = "subtrack_prefs"
    private const val KEY_SELECTED_AVATAR = "selected_avatar_key"

    data class AvatarOption(
        val key: String,
        val label: String,
        val drawableRes: Int
    )

    val avatarOptions = listOf(
        AvatarOption("cloud_pastel", "Awan Pastel", R.drawable.ic_mascot_cute_full),
        AvatarOption("cloud_wink", "Awan Ceria", R.drawable.ic_mascot_subscriptions),
        AvatarOption("cloud_category", "Awan Juara", R.drawable.ic_mascot_category),
        AvatarOption("cloud_upcoming", "Awan Api", R.drawable.ic_mascot_upcoming),
        AvatarOption("default_avatar", "Klasik", R.drawable.ic_avatar_default)
    )

    fun getSavedAvatarKey(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_SELECTED_AVATAR, "cloud_pastel") ?: "cloud_pastel"
    }

    fun saveAvatarKey(context: Context, key: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_SELECTED_AVATAR, key).apply()
    }

    fun getAvatarDrawableRes(context: Context): Int {
        val key = getSavedAvatarKey(context)
        return avatarOptions.firstOrNull { it.key == key }?.drawableRes ?: R.drawable.ic_mascot_cute_full
    }
}
