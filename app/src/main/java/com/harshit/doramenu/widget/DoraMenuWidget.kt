package com.harshit.doramenu.widget

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.background
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.harshit.doramenu.MainActivity
import com.harshit.doramenu.R
import com.harshit.doramenu.data.LocalStore
import com.harshit.doramenu.data.MenuRepository
import com.harshit.doramenu.data.NextMealResolver

class DoraMenuWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val choice = LocalStore.readChoice(context)
        val feed = choice?.let { MenuRepository.readCached(context, it) }
        val next = feed?.let { NextMealResolver.find(it) }

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(Color(0xFF082B5E))
                    .appWidgetBackground()
                    .cornerRadius(26.dp)
                    .clickable(actionStartActivity(Intent(context, MainActivity::class.java)))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "DORA-MENU",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF7DEBFF)),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Spacer(GlanceModifier.defaultWeight())
                    Text(
                        text = "VIT VELLORE",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFB9D8F6)),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
                Spacer(GlanceModifier.height(5.dp))
                if (next != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = if (next.status.name == "NOW_SERVING") "NOW SERVING" else "NEXT MEAL",
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFFFFD85D)),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Spacer(GlanceModifier.height(2.dp))
                            Text(
                                text = next.kind.label,
                                style = TextStyle(
                                    color = ColorProvider(Color.White),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Spacer(GlanceModifier.height(4.dp))
                            Text(
                                text = next.items.take(4).joinToString(" · "),
                                maxLines = 3,
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFFD9EAFE)),
                                    fontSize = 11.sp,
                                ),
                            )
                            Spacer(GlanceModifier.height(5.dp))
                            Text(
                                text = "${next.start} – ${next.end}",
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFF7DEBFF)),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                            )
                        }
                        Spacer(GlanceModifier.width(4.dp))
                        Image(
                            provider = ImageProvider(R.drawable.pocket_companion),
                            contentDescription = "DORA-MENU pocket companion",
                            modifier = GlanceModifier.size(96.dp),
                        )
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = if (choice == null) "POCKET NOT CONFIGURED" else "NO MENU PUBLISHED",
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFFFFD85D)),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Text(
                                text = if (choice == null) "Tap to choose your VIT mess" else "Tap to refresh the VIT menu",
                                style = TextStyle(color = ColorProvider(Color.White), fontSize = 14.sp),
                            )
                        }
                        Image(
                            provider = ImageProvider(R.drawable.pocket_companion),
                            contentDescription = "Pocket companion",
                            modifier = GlanceModifier.size(82.dp),
                        )
                    }
                }
                Spacer(GlanceModifier.height(5.dp))
                Text(
                    text = "TAP TO OPEN THE 4D POCKET  ↗",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF9DC9F7)),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
    }
}
