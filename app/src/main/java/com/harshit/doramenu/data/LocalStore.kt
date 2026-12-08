package com.harshit.doramenu.data

import android.content.Context

object LocalStore {
    private const val PREFS = "dora_menu_local"
    private const val KEY_HOSTEL = "selected_hostel"
    private const val KEY_MESS = "selected_mess"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun readChoice(context: Context): MenuChoice? {
        val store = prefs(context)
        val hostel = store.getInt(KEY_HOSTEL, 0)
        val mess = store.getInt(KEY_MESS, 0)
        return if (hostel in 1..2 && mess in 1..3) MenuChoice(hostel, mess) else null
    }

    fun saveChoice(context: Context, choice: MenuChoice) {
        prefs(context).edit()
            .putInt(KEY_HOSTEL, choice.hostel)
            .putInt(KEY_MESS, choice.mess)
            .apply()
    }

    fun saveMenuJson(context: Context, choice: MenuChoice, rawJson: String) {
        prefs(context).edit()
            .putString(menuKey(choice), rawJson)
            .putLong(updatedKey(choice), System.currentTimeMillis())
            .apply()
    }

    fun readMenuJson(context: Context, choice: MenuChoice): String? =
        prefs(context).getString(menuKey(choice), null)

    fun lastUpdated(context: Context, choice: MenuChoice): Long? {
        val value = prefs(context).getLong(updatedKey(choice), 0L)
        return value.takeIf { it > 0L }
    }

    private fun menuKey(choice: MenuChoice) = "menu_${choice.hostel}_${choice.mess}"
    private fun updatedKey(choice: MenuChoice) = "updated_${choice.hostel}_${choice.mess}"
}
