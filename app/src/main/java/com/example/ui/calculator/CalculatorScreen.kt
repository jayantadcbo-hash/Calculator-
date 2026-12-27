package com.example.ui.calculator

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    onUnlockVault: () -> Unit
) {
    val context = LocalContext.current
    val expression by viewModel.displayExpression.collectAsStateWithLifecycle()
    val currentInput by viewModel.currentInput.collectAsStateWithLifecycle()

    var showHintDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is CalculatorEvent.UnlockVault -> {
                    triggerVibration(context)
                    onUnlockVault()
                }
                is CalculatorEvent.ShowToast -> {}
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calculator_screen"),
        color = Color(0xFF121318) // Deep realistic dark calculator background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            // Top Bar: Info/Hint button disguised subtly
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF1E202B))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Vault Safe Indicator",
                        tint = Color(0xFFFF9F0A),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(
                        text = "Standard Calculator",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                IconButton(
                    onClick = { showHintDialog = !showHintDialog },
                    modifier = Modifier.testTag("calculator_hint_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "PIN Hint",
                        tint = Color(0xFF8E8E93)
                    )
                }
            }

            // Optional Hint Banner for first time user
            AnimatedVisibility(
                visible = showHintDialog,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2230)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Secret Vault Access",
                            color = Color(0xFFFF9F0A),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Enter your secret PIN (Default: 1234) followed by the equals sign '=' to open the vault. Example: 1234=",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Display Screen Area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                // Secondary expression line
                Text(
                    text = expression,
                    fontSize = 24.sp,
                    color = Color(0xFF8E8E93),
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Primary Output Display line
                Text(
                    text = currentInput,
                    fontSize = when {
                        currentInput.length > 10 -> 38.sp
                        currentInput.length > 7 -> 48.sp
                        else -> 60.sp
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Light,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Keypad Grid Rows
            val buttonSpacing = 12.dp

            // Row 1: AC, C, %, ÷
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = buttonSpacing / 2),
                horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
            ) {
                CalcButton("AC", Color(0xFFA5A5A5), Color.Black, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onAllClearClick()
                }
                CalcButton("C", Color(0xFFA5A5A5), Color.Black, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onClearClick()
                }
                CalcButton("%", Color(0xFFA5A5A5), Color.Black, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onPercentageClick()
                }
                CalcButton("÷", Color(0xFFFF9F0A), Color.White, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onOperatorClick("÷")
                }
            }

            // Row 2: 7, 8, 9, ×
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = buttonSpacing / 2),
                horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
            ) {
                CalcButton("7", Color(0xFF333333), Color.White, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onNumberClick("7")
                }
                CalcButton("8", Color(0xFF333333), Color.White, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onNumberClick("8")
                }
                CalcButton("9", Color(0xFF333333), Color.White, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onNumberClick("9")
                }
                CalcButton("×", Color(0xFFFF9F0A), Color.White, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onOperatorClick("×")
                }
            }

            // Row 3: 4, 5, 6, −
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = buttonSpacing / 2),
                horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
            ) {
                CalcButton("4", Color(0xFF333333), Color.White, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onNumberClick("4")
                }
                CalcButton("5", Color(0xFF333333), Color.White, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onNumberClick("5")
                }
                CalcButton("6", Color(0xFF333333), Color.White, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onNumberClick("6")
                }
                CalcButton("−", Color(0xFFFF9F0A), Color.White, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onOperatorClick("−")
                }
            }

            // Row 4: 1, 2, 3, +
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = buttonSpacing / 2),
                horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
            ) {
                CalcButton("1", Color(0xFF333333), Color.White, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onNumberClick("1")
                }
                CalcButton("2", Color(0xFF333333), Color.White, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onNumberClick("2")
                }
                CalcButton("3", Color(0xFF333333), Color.White, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onNumberClick("3")
                }
                CalcButton("+", Color(0xFFFF9F0A), Color.White, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onOperatorClick("+")
                }
            }

            // Row 5: 0, ., ⌫, =
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = buttonSpacing / 2),
                horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
            ) {
                CalcButton("0", Color(0xFF333333), Color.White, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onNumberClick("0")
                }
                CalcButton(".", Color(0xFF333333), Color.White, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onDecimalClick()
                }
                CalcIconButton(
                    icon = Icons.Default.Backspace,
                    bgColor = Color(0xFF333333),
                    iconColor = Color.White,
                    modifier = Modifier.weight(1f)
                ) {
                    triggerVibration(context)
                    viewModel.onBackspaceClick()
                }
                CalcButton("=", Color(0xFFFF9F0A), Color.White, Modifier.weight(1f)) {
                    triggerVibration(context)
                    viewModel.onEqualsClick()
                }
            }
        }
    }
}

@Composable
fun CalcButton(
    text: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.3f)),
                onClick = onClick
            )
            .testTag("calc_button_$text"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium,
            color = textColor
        )
    }
}

@Composable
fun CalcIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bgColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.3f)),
                onClick = onClick
            )
            .testTag("calc_button_backspace"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Backspace",
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
    }
}

private fun triggerVibration(context: Context) {
    try {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        if (vibrator?.hasVibrator() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(20, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(20)
            }
        }
    } catch (_: Exception) {}
}
