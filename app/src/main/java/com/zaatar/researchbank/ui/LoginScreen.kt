package com.zaatar.researchbank.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaatar.researchbank.R

private val FieldFill = Color(0xFFF3EBDD)

@Composable
fun LoginScreen(
    loading: Boolean,
    serverError: String?,
    onLogin: (username: String, password: String) -> Unit
) {
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }
    var entered by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) { entered = true }

    fun submit() {
        info = null
        when {
            username.isBlank() -> localError = "يرجى إدخال اسم المستخدم"
            password.isEmpty() -> localError = "يرجى إدخال كلمة المرور"
            else -> {
                localError = null
                focusManager.clearFocus()
                onLogin(username.trim(), password)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ForestDeep, Forest, Color(0xFF0D352A), ForestLight)
                )
            )
    ) {
        LoginBackdrop(Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(visible = entered, enter = fadeIn(tween(650))) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ResearchBadge()
                    Spacer(Modifier.height(18.dp))
                    ZaatarMark(
                        modifier = Modifier.size(100.dp),
                        ring = Gold,
                        leaf = GoldSoft,
                        accent = Gold,
                        backdrop = ForestDeep.copy(alpha = 0.42f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "بنك زعتر",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp, lineHeight = 60.sp),
                        color = Ivory,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "BANK ZAATAR",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 4.4.sp),
                        color = GoldSoft.copy(alpha = 0.9f),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HorizontalDivider(Modifier.width(34.dp), color = Gold.copy(alpha = 0.44f))
                        Text(
                            text = "  حيث تنمو الثقة  ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GoldSoft.copy(alpha = 0.95f),
                            fontWeight = FontWeight.Medium
                        )
                        HorizontalDivider(Modifier.width(34.dp), color = Gold.copy(alpha = 0.44f))
                    }
                    Spacer(Modifier.height(24.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(30.dp),
                        color = Ivory,
                        shadowElevation = 18.dp,
                        tonalElevation = 0.dp
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp)) {
                            Text(
                                text = "أهلًا بعودتك",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Ink
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "سجّل دخولك لمتابعة حسابك بكل طمأنينة",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedInk
                            )
                            Spacer(Modifier.height(22.dp))

                            FieldLabel("اسم المستخدم")
                            AuthField(
                                value = username,
                                onValueChange = { username = it; localError = null },
                                placeholder = "أدخل اسم المستخدم",
                                glyph = Glyph.User,
                                enabled = !loading,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                )
                            )
                            Spacer(Modifier.height(16.dp))
                            FieldLabel("كلمة المرور")
                            AuthField(
                                value = password,
                                onValueChange = { password = it; localError = null },
                                placeholder = "أدخل كلمة المرور",
                                glyph = Glyph.Lock,
                                enabled = !loading,
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { submit() }),
                                trailing = {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(enabled = !loading) { passwordVisible = !passwordVisible }
                                            .padding(horizontal = 6.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = if (passwordVisible) "إخفاء" else "إظهار",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 0.sp),
                                            color = GoldDeep,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            )

                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "جلسة محلية خاصة بهذا الجهاز",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedInk
                                )
                                Text(
                                    text = "نسيت كلمة المرور؟",
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable(enabled = !loading) {
                                            info = "استرجاع الحساب غير مفعّل في النموذج البحثي. استخدم أي اسم مستخدم وكلمة مرور غير فارغين."
                                        }
                                        .padding(horizontal = 4.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldDeep,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            val message = localError ?: serverError
                            if (message != null) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ErrorRed,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            if (info != null) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = info ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GoldDeep,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(Modifier.height(18.dp))
                            Button(
                                onClick = { submit() },
                                enabled = !loading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Gold,
                                    contentColor = ForestDeep,
                                    disabledContainerColor = Gold.copy(alpha = 0.55f),
                                    disabledContentColor = ForestDeep.copy(alpha = 0.65f)
                                ),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 5.dp,
                                    pressedElevation = 1.dp,
                                    disabledElevation = 0.dp
                                )
                            ) {
                                if (loading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(23.dp),
                                        color = ForestDeep,
                                        strokeWidth = 2.4.dp
                                    )
                                } else {
                                    Text(
                                        text = "تسجيل الدخول",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ForestDeep,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            Surface(
                                color = Gold.copy(alpha = 0.11f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = "نسخة للعرض: أي اسم مستخدم وكلمة مرور غير فارغين يكفيان للدخول.",
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedInk
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "تطبيق محاكاة مصرفية لأغراض البحث الأمني",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldSoft.copy(alpha = 0.84f),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "لا تُدخل بيانات حقيقية أو بيانات بطاقات فعلية",
                        style = MaterialTheme.typography.bodySmall,
                        color = Ivory.copy(alpha = 0.55f)
                    )
                    Spacer(Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun LoginBackdrop(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(Gold.copy(alpha = 0.045f), radius = w * 0.68f, center = Offset(w * 0.93f, h * 0.04f))
        drawCircle(Gold.copy(alpha = 0.075f), radius = w * 0.56f, center = Offset(w * 0.93f, h * 0.04f), style = Stroke(width = 1.3.dp.toPx()))
        drawCircle(Gold.copy(alpha = 0.04f), radius = w * 0.44f, center = Offset(w * 0.06f, h * 0.84f), style = Stroke(width = 1.dp.toPx()))
        zaatarWatermark(
            center = Offset(w * 0.88f, h * 0.16f),
            radius = w * 0.31f,
            color = Gold,
            rotationDegrees = 26f,
            alpha = 0.055f
        )
        zaatarWatermark(
            center = Offset(w * 0.08f, h * 0.73f),
            radius = w * 0.30f,
            color = Ivory,
            rotationDegrees = -38f,
            alpha = 0.026f
        )
    }
}

@Composable
private fun ResearchBadge() {
    Surface(
        color = ForestDeep.copy(alpha = 0.32f),
        shape = RoundedCornerShape(50),
        modifier = Modifier.border(1.dp, Gold.copy(alpha = 0.32f), RoundedCornerShape(50))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(5.dp).background(Gold, CircleShape))
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.research_badge),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = GoldSoft,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(start = 2.dp, bottom = 7.dp),
        style = MaterialTheme.typography.labelMedium,
        color = Ink,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    glyph: Glyph,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailing: (@Composable () -> Unit)? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        targetValue = if (focused) GoldDeep else Hairline,
        animationSpec = tween(180),
        label = "field border"
    )
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink, fontWeight = FontWeight.Medium),
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        interactionSource = interaction,
        cursorBrush = SolidColor(GoldDeep),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(FieldFill)
                    .border(1.dp, borderColor, RoundedCornerShape(17.dp))
                    .padding(horizontal = 15.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LineGlyph(
                    glyph = glyph,
                    color = if (focused) GoldDeep else MutedInk.copy(alpha = 0.88f),
                    modifier = Modifier.size(21.dp),
                    strokeWidth = 1.65f
                )
                Spacer(Modifier.width(11.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MutedInk.copy(alpha = 0.68f)
                        )
                    }
                    innerTextField()
                }
                if (trailing != null) {
                    Spacer(Modifier.width(6.dp))
                    trailing()
                }
            }
        }
    )
}
