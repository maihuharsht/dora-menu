package com.harshit.doramenu.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

object MenuRepository {
    private const val BASE_URL = "https://messit.vinnovateit.com/menu-data"

    fun feedUrl(choice: MenuChoice): String =
        "$BASE_URL/hostel-${choice.hostel}-mess-${choice.mess}.json"

    suspend fun loadLatest(context: Context, choice: MenuChoice): MenuLoadResult {
        return try {
            val feed = refresh(context, choice)
            MenuLoadResult(
                feed = feed,
                fromCache = false,
                lastUpdatedMillis = LocalStore.lastUpdated(context, choice),
            )
        } catch (error: Exception) {
            val cached = LocalStore.readMenuJson(context, choice)?.let(::parseFeed)
            MenuLoadResult(
                feed = cached,
                fromCache = cached != null,
                lastUpdatedMillis = LocalStore.lastUpdated(context, choice),
                message = if (cached != null) {
                    "Offline mode · showing the last saved VIT menu"
                } else {
                    "Couldn't load the VIT menu. Check your connection and try again."
                },
            )
        }
    }

    suspend fun refresh(context: Context, choice: MenuChoice): MenuFeed = withContext(Dispatchers.IO) {
        val connection = (URL(feedUrl(choice)).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "DORA-MENU-Android/0.1")
        }

        try {
            val status = connection.responseCode
            if (status !in 200..299) {
                throw IllegalStateException("VIT menu feed returned HTTP $status")
            }
            val rawJson = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val feed = parseFeed(rawJson)
                ?: throw IllegalStateException("The VIT menu feed was empty or had an unexpected format")
            if (feed.hostel != choice.hostel || feed.mess != choice.mess) {
                throw IllegalStateException("The selected mess did not match the returned menu")
            }
            LocalStore.saveMenuJson(context, choice, rawJson)
            feed
        } finally {
            connection.disconnect()
        }
    }

    fun readCached(context: Context, choice: MenuChoice): MenuFeed? =
        LocalStore.readMenuJson(context, choice)?.let(::parseFeed)

    fun parseFeed(rawJson: String): MenuFeed? = runCatching {
        val root = JSONObject(rawJson)
        val hostel = root.getInt("hostel")
        val mess = root.getInt("mess")
        val menuArray = root.optJSONArray("menu") ?: return null
        val days = buildList {
            for (i in 0 until menuArray.length()) {
                val dayObject = menuArray.optJSONObject(i) ?: continue
                val date = runCatching { LocalDate.parse(dayObject.getString("date")) }.getOrNull() ?: continue
                val mealsArray = dayObject.optJSONArray("menu") ?: continue
                val meals = buildList {
                    for (j in 0 until mealsArray.length()) {
                        val mealObject = mealsArray.optJSONObject(j) ?: continue
                        val type = mealObject.optInt("type", -1)
                        val items = mealObject.optString("menu", "")
                        if (MealKind.fromFeedType(type) != null && items.isNotBlank()) {
                            add(MealMenu(type, items))
                        }
                    }
                }
                add(DayMenu(date, meals))
            }
        }.sortedBy(DayMenu::date)
        if (days.isEmpty()) null else MenuFeed(hostel, mess, days)
    }.getOrNull()
}
