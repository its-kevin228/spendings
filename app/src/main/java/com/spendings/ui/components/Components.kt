package com.spendings.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spendings.ui.theme.Manrope
import com.spendings.ui.theme.SpendingsColors

fun Modifier.readableWidth(): Modifier = widthIn(max = 560.dp).fillMaxWidth()

@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    centered: Boolean = false,
    onBack: (() -> Unit)? = null,
    backDescription: String = "",
    onMenu: (() -> Unit)? = null,
    menuIcon: ImageVector? = null,
    menuDescription: String? = null,
) {
    Box(modifier.fillMaxWidth().height(52.dp)) {
        if (onBack != null) {
            CircleIconButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                description = backDescription,
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart),
            )
        }
        Text(
            text = title,
            modifier = Modifier
                .align(if (centered) Alignment.Center else Alignment.CenterStart)
                .padding(horizontal = if (centered) 56.dp else 0.dp)
                .padding(end = if (!centered && onMenu != null) 56.dp else 0.dp),
            color = SpendingsColors.TextPrimary,
            fontFamily = Manrope,
            fontWeight = if (centered) FontWeight.Medium else FontWeight.SemiBold,
            fontSize = if (centered) 18.sp else 22.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
        )
        if (onMenu != null && menuIcon != null && menuDescription != null) {
            CircleIconButton(
                icon = menuIcon,
                description = menuDescription,
                onClick = onMenu,
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }
    }
}

@Composable
fun CircleIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(SpendingsColors.CardSecondary)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = SpendingsColors.TextPrimary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
fun IconBubble(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    container: androidx.compose.ui.graphics.Color = SpendingsColors.CardSecondary,
    tint: androidx.compose.ui.graphics.Color = SpendingsColors.TextPrimary,
    bubble: Dp = 42.dp,
) {
    Box(
        modifier
            .size(bubble)
            .clip(CircleShape)
            .background(container),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(bubble * 0.46f),
        )
    }
}

@Composable
fun ProgressTrack(
    fraction: Float,
    modifier: Modifier = Modifier,
) {
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 420),
        label = "progress",
    )
    Box(
        modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(SpendingsColors.EmeraldDark),
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated)
                .background(SpendingsColors.Emerald),
        )
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SpendingsColors.Emerald,
            contentColor = SpendingsColors.OnEmerald,
            disabledContainerColor = SpendingsColors.EmeraldDark,
            disabledContentColor = SpendingsColors.TextSecondary,
        ),
    ) {
        Text(
            text = text,
            fontFamily = Manrope,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
        )
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = SpendingsColors.TextPrimary,
        fontFamily = Manrope,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
    )
}

@Composable
fun QuietCard(
    modifier: Modifier = Modifier,
    container: androidx.compose.ui.graphics.Color = SpendingsColors.Card,
    bordered: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(container)
            .then(
                if (bordered) {
                    Modifier.border(1.dp, SpendingsColors.Border, RoundedCornerShape(28.dp))
                } else {
                    Modifier
                },
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(20.dp),
    ) {
        content()
    }
}

@Composable
fun LoadingPane(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            color = SpendingsColors.Emerald,
            trackColor = SpendingsColors.EmeraldDark,
            strokeWidth = 3.dp,
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
fun MessagePane(
    message: String,
    action: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            color = SpendingsColors.TextSecondary,
            fontFamily = Manrope,
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        PrimaryButton(text = action, onClick = onAction, modifier = Modifier.widthIn(max = 240.dp))
    }
}

@Composable
fun LeafMark(modifier: Modifier = Modifier) {
    val color = SpendingsColors.Emerald
    Canvas(modifier) {
        val stroke = Stroke(
            width = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        fun leaf(origin: Offset, scale: Float): Path {
            val path = Path()
            path.moveTo(origin.x, origin.y + 22f * scale)
            path.cubicTo(
                origin.x - 26f * scale,
                origin.y + 6f * scale,
                origin.x - 18f * scale,
                origin.y - 24f * scale,
                origin.x + 2f * scale,
                origin.y - 28f * scale,
            )
            path.cubicTo(
                origin.x + 22f * scale,
                origin.y - 22f * scale,
                origin.x + 24f * scale,
                origin.y + 8f * scale,
                origin.x,
                origin.y + 22f * scale,
            )
            path.close()
            return path
        }
        val main = leaf(Offset(size.width * 0.62f, size.height * 0.46f), size.width / 78f)
        drawPath(main, color.copy(alpha = 0.14f))
        drawPath(main, color.copy(alpha = 0.88f), style = stroke)
        val vein = Path().apply {
            moveTo(size.width * 0.62f, size.height * 0.72f)
            quadraticTo(size.width * 0.56f, size.height * 0.46f, size.width * 0.66f, size.height * 0.18f)
        }
        drawPath(vein, color.copy(alpha = 0.65f), style = stroke)
        val small = leaf(Offset(size.width * 0.34f, size.height * 0.72f), size.width / 140f)
        drawPath(small, color.copy(alpha = 0.5f), style = stroke)
    }
}

@Composable
fun MoneyText(
    text: String,
    modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color = SpendingsColors.TextPrimary,
    size: androidx.compose.ui.unit.TextUnit = 20.sp,
) {
    Text(
        text = text,
        modifier = modifier,
        style = TextStyle(
            color = color,
            fontFamily = Manrope,
            fontWeight = FontWeight.SemiBold,
            fontSize = size,
            letterSpacing = (-0.4).sp,
            fontFeatureSettings = "tnum",
        ),
    )
}
