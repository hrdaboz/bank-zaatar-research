package com.zaatar.researchbank.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaatar.researchbank.BuildConfig
import com.zaatar.researchbank.R
import com.zaatar.researchbank.data.UserSession
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val CardTeal = Color(0xFF0D3B2E)
private val Mint = Color(0xFF7AD6A5)

private data class DemoTransaction(
    val title: String,
    val caption: String,
    val amount: String,
    val glyph: Glyph,
    val positive: Boolean
)

private val demoTransactions = listOf(
    DemoTransaction("راتب شهري", "تحويل وارد · اليوم، 8:15 ص", "+240,000 ر.ي", Glyph.Income, true),
    DemoTransaction("مقهى زعتر", "مشتريات · أمس، 5:40 م", "−8,500 ر.ي", Glyph.Expense, false),
    DemoTransaction("سداد فاتورة الكهرباء", "تحويل صادر · أمس، 11:20 ص", "−24,000 ر.ي", Glyph.Receipt, false)
)

private data class QuickAction(val label: String, val glyph: Glyph)

private val quickActions = listOf(
    QuickAction("تحويل", Glyph.Transfer),
    QuickAction("الفواتير", Glyph.Receipt),
    QuickAction("الكشف", Glyph.Statement),
    QuickAction("المزيد", Glyph.More)
)

@Composable
fun HomeScreen(session: UserSession, onLogout: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val time = remember(session.issuedAt) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(session.issuedAt))
    }
    val demoNotice = "هذه لوحة عرض بحثية. بيانات الحساب والحركات المعروضة ثابتة ووهمية وغير مخزّنة."

    fun notifyDemo() {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(demoNotice)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Ivory, Color(0xFFF0E6D4))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            DashboardHeader(session.username, time)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-78).dp)
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                ) {
                    BalanceCard()
                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        quickActions.forEach { action ->
                            QuickActionTile(
                                action = action,
                                modifier = Modifier.weight(1f),
                                onClick = { notifyDemo() }
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    TransactionsCard(onMore = { notifyDemo() })
                    Spacer(Modifier.height(18.dp))
                    Surface(
                        onClick = onLogout,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, Forest.copy(alpha = 0.20f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LineGlyph(Glyph.Logout, color = Forest, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(9.dp))
                            Text(
                                text = "تسجيل الخروج",
                                style = MaterialTheme.typography.labelLarge,
                                color = Forest,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = if (BuildConfig.SECURITY_MODE == "vulnerable") {
                            "نسخة المختبَر البحثية · جميع بيانات العرض وهمية"
                        } else {
                            "النسخة المحصّنة للمقارنة البحثية · جميع بيانات العرض وهمية"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedInk.copy(alpha = 0.82f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(24.dp))
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) { data ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ForestDeep,
                contentColor = Ivory,
                shadowElevation = 10.dp
            ) {
                Text(
                    text = data.visuals.message,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun DashboardHeader(username: String, time: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 38.dp, bottomEnd = 38.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(ForestDeep, Forest, CardTeal, ForestLight),
                    start = Offset.Zero,
                    end = Offset(1100f, 760f)
                )
            )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                color = Gold.copy(alpha = 0.05f),
                radius = size.width * 0.56f,
                center = Offset(size.width * 0.94f, size.height * 0.08f)
            )
            drawCircle(
                color = Gold.copy(alpha = 0.12f),
                radius = size.width * 0.48f,
                center = Offset(size.width * 0.94f, size.height * 0.08f),
                style = Stroke(width = 1.2.dp.toPx())
            )
            zaatarWatermark(
                center = Offset(size.width * 0.08f, size.height * 0.52f),
                radius = size.width * 0.27f,
                color = Gold,
                rotationDegrees = -28f,
                alpha = 0.065f
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 106.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ZaatarMark(
                        modifier = Modifier.size(36.dp),
                        ring = Gold,
                        leaf = GoldSoft,
                        accent = Gold
                    )
                    Spacer(Modifier.width(9.dp))
                    Column {
                        Text(
                            text = "بنك زعتر",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                            color = Ivory
                        )
                        Text(
                            text = "BANK ZAATAR",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, letterSpacing = 2.3.sp),
                            color = GoldSoft.copy(alpha = 0.86f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Surface(
                    color = Ivory.copy(alpha = 0.075f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, Gold.copy(alpha = 0.24f), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(5.dp).background(Gold, CircleShape))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "بحث أمني · عرض",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = GoldSoft
                        )
                    }
                }
            }
            Spacer(Modifier.height(27.dp))
            Text(
                text = "أهلًا بعودتك،",
                style = MaterialTheme.typography.titleMedium,
                color = Ivory.copy(alpha = 0.62f),
                fontWeight = FontWeight.Normal
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = username,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp),
                color = Ivory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = Ivory.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(6.dp).background(Mint, CircleShape))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "جلسة نشطة",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = Ivory.copy(alpha = 0.9f)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "آخر دخول $time",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = GoldSoft.copy(alpha = 0.80f)
                )
            }
        }
    }
}

@Composable
private fun BalanceCard() {
    val shape = RoundedCornerShape(30.dp)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = Forest,
        shadowElevation = 16.dp,
        tonalElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(ForestDeep, Color(0xFF0B382A), ForestLight, Color(0xFF0E4636)),
                        start = Offset.Zero,
                        end = Offset(1000f, 620f)
                    )
                )
                .border(1.dp, Gold.copy(alpha = 0.52f), shape)
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    color = Gold.copy(alpha = 0.075f),
                    radius = size.width * 0.42f,
                    center = Offset(size.width * 0.88f, size.height * 0.05f)
                )
                drawCircle(
                    color = Gold.copy(alpha = 0.14f),
                    radius = size.width * 0.34f,
                    center = Offset(size.width * 0.88f, size.height * 0.05f),
                    style = Stroke(width = 1.dp.toPx())
                )
                zaatarWatermark(
                    center = Offset(size.width * 0.90f, size.height * 0.57f),
                    radius = size.width * 0.19f,
                    color = Gold,
                    rotationDegrees = 24f,
                    alpha = 0.10f
                )
            }
            Column(modifier = Modifier.padding(horizontal = 22.dp, vertical = 21.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "الحساب الجاري",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldSoft.copy(alpha = 0.92f),
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "••••  4821",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ivory.copy(alpha = 0.88f),
                            textDirection = TextDirection.Ltr
                        )
                    }
                    ZaatarMark(
                        modifier = Modifier.size(35.dp),
                        ring = Gold,
                        leaf = GoldSoft,
                        accent = Gold
                    )
                }
                Spacer(Modifier.height(23.dp))
                Text(
                    text = "الرصيد المتاح",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = Ivory.copy(alpha = 0.58f)
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "1,248,500",
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 38.sp, lineHeight = 48.sp),
                        color = Ivory,
                        textDirection = TextDirection.Ltr,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ر.ي",
                        modifier = Modifier.padding(bottom = 7.dp),
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldSoft
                    )
                }
                Spacer(Modifier.height(18.dp))
                HorizontalDivider(color = Ivory.copy(alpha = 0.11f))
                Spacer(Modifier.height(13.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "بطاقة العرض",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = GoldSoft.copy(alpha = 0.76f)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "••••  ••••  ••••  7042",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, letterSpacing = 0.7.sp),
                            color = Ivory.copy(alpha = 0.84f),
                            textDirection = TextDirection.Ltr
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "صالحة حتى",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = GoldSoft.copy(alpha = 0.76f)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "09/29",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, letterSpacing = 0.7.sp),
                            color = Ivory.copy(alpha = 0.84f),
                            textDirection = TextDirection.Ltr
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(action: QuickAction, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(19.dp),
        color = SurfaceWarm,
        border = BorderStroke(1.dp, Hairline.copy(alpha = 0.80f)),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 13.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(43.dp)
                    .clip(CircleShape)
                    .background(Gold.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                LineGlyph(action.glyph, color = GoldDeep, modifier = Modifier.size(22.dp), strokeWidth = 1.6f)
            }
            Spacer(Modifier.height(7.dp))
            Text(
                text = action.label,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = Ink,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TransactionsCard(onMore: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = SurfaceWarm.copy(alpha = 0.95f),
        border = BorderStroke(1.dp, Hairline.copy(alpha = 0.72f)),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 19.dp, vertical = 19.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "آخر العمليات",
                        style = MaterialTheme.typography.titleLarge,
                        color = Ink
                    )
                    Text(
                        text = "ملخص النشاط الأخير",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MutedInk
                    )
                }
                Surface(
                    onClick = onMore,
                    shape = RoundedCornerShape(50),
                    color = Gold.copy(alpha = 0.13f)
                ) {
                    Text(
                        text = "عرض الكل",
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.sp),
                        color = GoldDeep,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            demoTransactions.forEachIndexed { index, item ->
                TransactionRow(item)
                if (index != demoTransactions.lastIndex) {
                    HorizontalDivider(color = Hairline.copy(alpha = 0.62f))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "أرقام وحركات توضيحية للتصميم فقط.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                color = MutedInk.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
private fun TransactionRow(item: DemoTransaction) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(if (item.positive) Color(0xFFE2F0E8) else Color(0xFFF4EAD9)),
            contentAlignment = Alignment.Center
        ) {
            LineGlyph(
                item.glyph,
                color = if (item.positive) Positive else GoldDeep,
                modifier = Modifier.size(21.dp),
                strokeWidth = 1.7f
            )
        }
        Spacer(Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = item.caption,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                color = MutedInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = item.amount,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp),
            color = if (item.positive) Positive else Negative,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            maxLines = 1
        )
    }
}
