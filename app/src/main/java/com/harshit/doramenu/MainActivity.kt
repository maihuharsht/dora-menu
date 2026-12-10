package com.harshit.doramenu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.harshit.doramenu.data.LocalStore
import com.harshit.doramenu.data.MealStatus
import com.harshit.doramenu.data.MenuChoice
import com.harshit.doramenu.data.MenuFeed
import com.harshit.doramenu.data.MenuRepository
import com.harshit.doramenu.data.NextMealResolver
import com.harshit.doramenu.data.UpcomingMeal
import androidx.glance.appwidget.updateAll
import com.harshit.doramenu.widget.DoraMenuWidget
import com.harshit.doramenu.widget.WidgetRefreshScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Ink = Color(0xFF041A3A)
private val DeepBlue = Color(0xFF082B5E)
private val ElectricBlue = Color(0xFF168BDB)
private val Cyan = Color(0xFF71E8FF)
private val CloudWhite = Color(0xFFEAF8FF)
private val Gold = Color(0xFFFFD85D)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
                    DoraMenuApp()
                }
            }
        }
    }
}

@Composable
private fun DoraMenuApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var choice by remember { mutableStateOf(LocalStore.readChoice(context)) }
    var showSettings by remember { mutableStateOf(choice == null) }
    var feed by remember { mutableStateOf<MenuFeed?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var lastUpdated by remember { mutableLongStateOf(0L) }
    var refreshKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(choice, refreshKey) {
        val selected = choice ?: return@LaunchedEffect
        isLoading = true
        val result = MenuRepository.loadLatest(context, selected)
        feed = result.feed
        statusMessage = result.message
        lastUpdated = result.lastUpdatedMillis ?: 0L
        isLoading = false
        runCatching { DoraMenuWidget().updateAll(context) }
        WidgetRefreshScheduler.schedule(context)
    }

    if (showSettings || choice == null) {
        SetupScreen(
            initialChoice = choice,
            onSave = { newChoice ->
                LocalStore.saveChoice(context, newChoice)
                choice = newChoice
                showSettings = false
                refreshKey += 1
                WidgetRefreshScheduler.schedule(context)
            },
        )
    } else {
        MainMenuScreen(
            choice = choice!!,
            feed = feed,
            isLoading = isLoading,
            statusMessage = statusMessage,
            lastUpdated = lastUpdated,
            onSettings = { showSettings = true },
            onRefresh = {
                val selected = choice!!
                scope.launch {
                    isLoading = true
                    val result = MenuRepository.loadLatest(context, selected)
                    feed = result.feed
                    statusMessage = result.message
                    lastUpdated = result.lastUpdatedMillis ?: 0L
                    isLoading = false
                    runCatching { DoraMenuWidget().updateAll(context) }
                }
            },
        )
    }
}

@Composable
private fun SetupScreen(
    initialChoice: MenuChoice?,
    onSave: (MenuChoice) -> Unit,
) {
    var hostel by remember(initialChoice) { mutableIntStateOf(initialChoice?.hostel ?: 1) }
    var mess by remember(initialChoice) { mutableIntStateOf(initialChoice?.mess ?: 1) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0D64B5), Ink))),
    ) {
        PortalBackdrop(Modifier.fillMaxSize(), rotation = 0f)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.pocket_companion),
                contentDescription = "DORA-MENU pocket companion",
                modifier = Modifier.size(190.dp),
                contentScale = ContentScale.Fit,
            )
            Text(
                text = "DORA-MENU",
                color = Cyan,
                fontSize = 31.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
            )
            Text(
                text = "LET'S SET YOUR 4D POCKET",
                color = CloudWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
            )
            Spacer(Modifier.height(26.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xEE082A5A)),
                border = BorderStroke(1.dp, Cyan.copy(alpha = 0.45f)),
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
                    Text("1 · YOUR HOSTEL", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        ChoiceChip("MEN'S", hostel == 1, Modifier.weight(1f)) { hostel = 1 }
                        ChoiceChip("LADIES'", hostel == 2, Modifier.weight(1f)) { hostel = 2 }
                    }
                    Text("2 · YOUR MESS", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChoiceChip("SPECIAL MESS", mess == 1, Modifier.fillMaxWidth()) { mess = 1 }
                        ChoiceChip("VEG MESS", mess == 2, Modifier.fillMaxWidth()) { mess = 2 }
                        ChoiceChip("NON-VEG MESS", mess == 3, Modifier.fillMaxWidth()) { mess = 3 }
                    }
                    Text(
                        text = "Only used to select your public VIT menu file. Saved on this device.",
                        color = Color(0xFFB8D5F4),
                        fontSize = 11.sp,
                    )
                    Button(
                        onClick = { onSave(MenuChoice(hostel, mess)) },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF17BDEB), contentColor = Ink),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Text("OPEN MY POCKET  ✦", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("VIT VELLORE · MENU ONLY · NO ACCOUNT", color = Color(0xFF9CC7EE), fontSize = 10.sp, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun ChoiceChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Color(0xFF1AAFE0) else Color(0xFF103A70))
            .border(1.dp, if (selected) Gold else Color(0xFF3675B6), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = if (selected) Ink else CloudWhite,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
        )
    }
}

@Composable
private fun MainMenuScreen(
    choice: MenuChoice,
    feed: MenuFeed?,
    isLoading: Boolean,
    statusMessage: String?,
    lastUpdated: Long,
    onSettings: () -> Unit,
    onRefresh: () -> Unit,
) {
    var now by remember { mutableStateOf(LocalDateTime.now(NextMealResolver.campusZone)) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            now = LocalDateTime.now(NextMealResolver.campusZone)
        }
    }
    val rotationTransition = rememberInfiniteTransition(label = "portal-orbit")
    val rotation by rotationTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(24_000, easing = LinearEasing), RepeatMode.Restart),
        label = "portal-rotation",
    )
    val next = remember(feed, now) { feed?.let { NextMealResolver.find(it, now) } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0E65B5), Color(0xFF092E68), Ink))),
    ) {
        PortalBackdrop(Modifier.fillMaxSize(), rotation)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(17.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("DORA-MENU", color = Cyan, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 1.3.sp)
                    Text("VIT VELLORE · ${choice.messLabel.uppercase(Locale.ROOT)}", color = CloudWhite.copy(alpha = 0.82f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF144A83))
                        .border(1.dp, Cyan.copy(alpha = 0.65f), CircleShape)
                        .clickable(onClick = onSettings),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("⚙", color = CloudWhite, fontSize = 22.sp)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF7CFFB2)))
                Text("4D POCKET ONLINE", color = Color(0xFFB5F5FF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.weight(1f))
                Text("MENU ONLY / 01", color = Color(0xFF9DCBF1), fontSize = 9.sp, letterSpacing = 1.sp)
            }

            if (next != null) {
                UpcomingMealCard(meal = next, now = now)
            } else if (isLoading) {
                LoadingPocket()
            } else {
                EmptyPocket(message = statusMessage ?: "No upcoming menu entry has been published for your selected mess yet.")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("SOURCE · VIT MESSIT", color = Color(0xFF99C8EE), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text(
                        text = if (lastUpdated > 0L) "Last sync · ${DateTimeFormatter.ofPattern("dd MMM, h:mm a", Locale.ENGLISH).format(java.time.Instant.ofEpochMilli(lastUpdated).atZone(NextMealResolver.campusZone))}" else "Waiting for first sync",
                        color = Color(0xFF6FA8D8),
                        fontSize = 10.sp,
                    )
                }
                OutlinedButton(
                    onClick = onRefresh,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Cyan.copy(alpha = 0.6f)),
                ) {
                    Text(if (isLoading) "SYNCING…" else "↻ SYNC", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (statusMessage != null) {
                Text(statusMessage, color = Gold, fontSize = 10.sp)
            }
            Text(
                "The menu comes from MessIT's published feed. Missing dates stay missing — no invented meals.",
                color = Color(0xFF729DC5),
                fontSize = 10.sp,
            )
        }
    }
}

@Composable
private fun UpcomingMealCard(meal: UpcomingMeal, now: LocalDateTime) {
    val isServing = meal.status == MealStatus.NOW_SERVING
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(24.dp, RoundedCornerShape(34.dp), spotColor = Cyan.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(34.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xF2082452)),
        border = BorderStroke(1.dp, Color(0xFF54DFFF).copy(alpha = 0.58f)),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("✦  ${if (isServing) "NOW SERVING" else "YOUR NEXT MEAL"}", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF0F4E83))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(if (isServing) "LIVE" else "PORTAL READY", color = Cyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(meal.kind.label.uppercase(Locale.ROOT), color = CloudWhite, fontSize = 29.sp, fontWeight = FontWeight.Black, lineHeight = 31.sp)
                    Text(
                        text = meal.date.format(DateTimeFormatter.ofPattern("EEE, dd MMM", Locale.ENGLISH)).uppercase(Locale.ROOT),
                        color = Color(0xFF9ACBF4),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    )
                    Text(
                        NextMealResolver.countdownLabel(meal, now),
                        color = if (isServing) Color(0xFF8CFFB8) else Gold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Image(
                    painter = painterResource(R.drawable.pocket_companion),
                    contentDescription = "Pocket companion presenting your next meal",
                    modifier = Modifier.size(150.dp),
                    contentScale = ContentScale.Fit,
                )
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF0D3A70))
                    .padding(14.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("INSIDE THE POCKET", color = Cyan, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                        Spacer(Modifier.weight(1f))
                        Text("${meal.items.size} ITEMS", color = Color(0xFF91BCE4), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    meal.items.take(8).forEach { item ->
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("✧", color = Gold, fontSize = 13.sp)
                            Text(
                                item,
                                color = CloudWhite,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    if (meal.items.size > 8) {
                        Text("+ ${meal.items.size - 8} more items", color = Color(0xFF9EC7EB), fontSize = 10.sp)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("⏱  ${meal.start.format(DateTimeFormatter.ofPattern("h:mm a"))} – ${meal.end.format(DateTimeFormatter.ofPattern("h:mm a"))}", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("TAP WIDGET TO OPEN ↗", color = Color(0xFF8DB8E3), fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            }
        }
    }
}

@Composable
private fun LoadingPocket() {
    Card(
        modifier = Modifier.fillMaxWidth().height(310.dp),
        shape = RoundedCornerShape(34.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xEE082A5A)),
        border = BorderStroke(1.dp, Cyan.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            CircularProgressIndicator(color = Cyan)
            Spacer(Modifier.height(14.dp))
            Text("OPENING THE 4D POCKET…", color = CloudWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text("Fetching your VIT menu", color = Color(0xFF9FC8ED), fontSize = 11.sp)
        }
    }
}

@Composable
private fun EmptyPocket(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(34.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xEE082A5A)),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.pocket_companion),
                contentDescription = "Pocket companion checking the menu",
                modifier = Modifier.size(150.dp),
            )
            Text("NO MENU IN THE TIME MACHINE", color = Gold, fontWeight = FontWeight.Black, fontSize = 13.sp)
            Text(message, color = CloudWhite, fontSize = 12.sp)
        }
    }
}

@Composable
private fun PortalBackdrop(modifier: Modifier = Modifier, rotation: Float) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width * 0.78f, size.height * 0.30f)
        val radius = size.minDimension * 0.29f
        drawCircle(Color(0xFF5BDFFF).copy(alpha = 0.08f), radius * 1.38f, center)
        drawCircle(Color(0xFF4BCFFF).copy(alpha = 0.22f), radius, center, style = Stroke(2.dp.toPx()))
        rotate(rotation, pivot = center) {
            drawArc(
                color = Gold.copy(alpha = 0.55f),
                startAngle = -45f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 1.12f, center.y - radius * 1.12f),
                size = androidx.compose.ui.geometry.Size(radius * 2.24f, radius * 2.24f),
                style = Stroke(width = 3.dp.toPx()),
            )
            drawArc(
                color = Cyan.copy(alpha = 0.55f),
                startAngle = 140f,
                sweepAngle = 95f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 1.24f, center.y - radius * 1.24f),
                size = androidx.compose.ui.geometry.Size(radius * 2.48f, radius * 2.48f),
                style = Stroke(width = 2.dp.toPx()),
            )
        }
        val stars = listOf(
            Offset(size.width * 0.12f, size.height * 0.15f),
            Offset(size.width * 0.38f, size.height * 0.24f),
            Offset(size.width * 0.90f, size.height * 0.58f),
            Offset(size.width * 0.16f, size.height * 0.72f),
            Offset(size.width * 0.72f, size.height * 0.84f),
        )
        stars.forEachIndexed { index, point ->
            drawCircle(if (index % 2 == 0) Gold.copy(alpha = 0.62f) else Cyan.copy(alpha = 0.72f), 2.dp.toPx(), point)
        }
        // Soft cloud puffs along the lower edge of the portal scene.
        val cloud = Color(0xFFBCEFFF).copy(alpha = 0.055f)
        drawCircle(cloud, 54.dp.toPx(), Offset(size.width * 0.08f, size.height * 0.93f))
        drawCircle(cloud, 70.dp.toPx(), Offset(size.width * 0.18f, size.height * 0.94f))
        drawCircle(cloud, 48.dp.toPx(), Offset(size.width * 0.29f, size.height * 0.95f))
    }
}
