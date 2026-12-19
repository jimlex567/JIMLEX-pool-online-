package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BannerMessage
import com.example.data.NoticeTone
import com.example.data.PasswordStrength
import com.example.data.PlayerAvatar
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DeepBaize
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianFelt
import com.example.ui.theme.RubyContainer
import com.example.ui.theme.RubyError
import com.example.ui.theme.SageSecondary
import com.example.ui.theme.SuccessContainer

@Composable
fun JimlexBrandLogo(
  modifier: Modifier = Modifier,
  compact: Boolean = false,
) {
  val emblemSize = if (compact) 46.dp else 92.dp
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier = Modifier
        .size(emblemSize)
        .clip(CircleShape)
        .border(
          width = if (compact) 1.5.dp else 2.dp,
          brush = Brush.linearGradient(listOf(GoldLight, GoldPrimary, GoldDeep)),
          shape = CircleShape,
        )
        .background(ObsidianFelt),
      contentAlignment = Alignment.Center,
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_jimlex_emblem_1797648253674),
        contentDescription = stringResource(R.string.cd_brand_emblem),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    }
    if (!compact) {
      Spacer(Modifier.height(14.dp))
      Text(
        text = stringResource(R.string.brand_title),
        style = MaterialTheme.typography.displayLarge.copy(
          fontSize = 36.sp,
          letterSpacing = 7.sp,
          color = IvoryText,
        ),
        maxLines = 1,
      )
      Spacer(Modifier.height(2.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          Modifier
            .width(28.dp)
            .height(1.dp)
            .background(Brush.horizontalGradient(listOf(Color.Transparent, GoldPrimary)))
        )
        Text(
          text = stringResource(R.string.brand_subtitle),
          style = MaterialTheme.typography.labelLarge.copy(
            fontFamily = CinzelFontFamily,
            fontSize = 13.sp,
            letterSpacing = 5.sp,
            color = GoldLight,
          ),
          maxLines = 1,
        )
        Box(
          Modifier
            .width(28.dp)
            .height(1.dp)
            .background(Brush.horizontalGradient(listOf(GoldPrimary, Color.Transparent)))
        )
      }
    }
  }
}

@Composable
fun GoldPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leadingIcon: ImageVector? = null,
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(14.dp),
    contentPadding = PaddingValues(0.dp),
    colors = ButtonDefaults.buttonColors(
      containerColor = Color.Transparent,
      disabledContainerColor = Color.Transparent,
      contentColor = ObsidianFelt,
      disabledContentColor = SageSecondary,
    ),
    modifier = modifier
      .fillMaxWidth()
      .height(54.dp),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          brush = if (enabled) {
            Brush.horizontalGradient(listOf(GoldDeep, GoldLight, GoldPrimary))
          } else {
            Brush.horizontalGradient(listOf(EmeraldBorder, EmeraldBorder))
          },
          shape = RoundedCornerShape(14.dp),
        )
        .padding(horizontal = 20.dp),
      contentAlignment = Alignment.Center,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        if (leadingIcon != null) {
          Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = if (enabled) ObsidianFelt else SageSecondary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(Modifier.width(10.dp))
        }
        Text(
          text = text,
          style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.2.sp,
          ),
          color = if (enabled) ObsidianFelt else SageSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun EmeraldActionButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leadingIcon: ImageVector? = null,
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(14.dp),
    colors = ButtonDefaults.buttonColors(
      containerColor = EmeraldPrimary,
      contentColor = ObsidianFelt,
      disabledContainerColor = EmeraldBorder,
      disabledContentColor = SageSecondary,
    ),
    modifier = modifier
      .fillMaxWidth()
      .height(52.dp),
  ) {
    if (leadingIcon != null) {
      Icon(
        imageVector = leadingIcon,
        contentDescription = null,
        modifier = Modifier.size(20.dp),
      )
      Spacer(Modifier.width(10.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.1.sp,
      ),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun LuxuryOutlineButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  accentColor: Color = GoldPrimary,
  leadingIcon: ImageVector? = null,
) {
  OutlinedButton(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.25.dp, accentColor.copy(alpha = 0.72f)),
    colors = ButtonDefaults.outlinedButtonColors(
      containerColor = ObsidianFelt.copy(alpha = 0.62f),
      contentColor = IvoryText,
    ),
    modifier = modifier
      .fillMaxWidth()
      .height(52.dp),
  ) {
    if (leadingIcon != null) {
      Icon(
        imageVector = leadingIcon,
        contentDescription = null,
        tint = accentColor,
        modifier = Modifier.size(19.dp),
      )
      Spacer(Modifier.width(10.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge.copy(
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.1.sp,
      ),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun PremiumTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  errorText: String? = null,
  isPassword: Boolean = false,
  passwordVisible: Boolean = false,
  onTogglePasswordVisibility: (() -> Unit)? = null,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  keyboardActions: KeyboardActions = KeyboardActions.Default,
  singleLine: Boolean = true,
  placeholder: String? = null,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    OutlinedTextField(
      value = value,
      onValueChange = onValueChange,
      label = { Text(label) },
      placeholder = placeholder?.let { { Text(it, color = SageSecondary.copy(alpha = 0.6f)) } },
      singleLine = singleLine,
      isError = errorText != null,
      leadingIcon = leadingIcon?.let {
        {
          Icon(
            imageVector = it,
            contentDescription = null,
            tint = if (errorText != null) RubyError else GoldPrimary,
            modifier = Modifier.size(20.dp),
          )
        }
      },
      trailingIcon = if (isPassword && onTogglePasswordVisibility != null) {
        {
          IconButton(onClick = onTogglePasswordVisibility) {
            Icon(
              imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
              contentDescription = stringResource(R.string.cd_toggle_password),
              tint = SageSecondary,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      } else null,
      visualTransformation = if (isPassword && !passwordVisible) {
        PasswordVisualTransformation()
      } else {
        VisualTransformation.None
      },
      keyboardOptions = keyboardOptions,
      keyboardActions = keyboardActions,
      shape = RoundedCornerShape(14.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = DeepBaize.copy(alpha = 0.9f),
        unfocusedContainerColor = DeepBaize.copy(alpha = 0.72f),
        errorContainerColor = RubyContainer.copy(alpha = 0.45f),
        focusedBorderColor = EmeraldPrimary,
        unfocusedBorderColor = EmeraldBorder,
        errorBorderColor = RubyError,
        focusedLabelColor = EmeraldBright,
        unfocusedLabelColor = SageSecondary,
        errorLabelColor = RubyError,
        focusedTextColor = IvoryText,
        unfocusedTextColor = IvoryText,
        cursorColor = GoldLight,
      ),
      modifier = Modifier.fillMaxWidth(),
    )
    AnimatedVisibility(visible = errorText != null, enter = fadeIn(), exit = fadeOut()) {
      Text(
        text = errorText.orEmpty(),
        style = MaterialTheme.typography.bodyMedium,
        color = RubyError,
        modifier = Modifier.padding(start = 12.dp, top = 5.dp),
      )
    }
  }
}

@Composable
fun PasswordStrengthMeter(
  strength: PasswordStrength,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      for (segment in 1..4) {
        val active = strength.score >= segment
        val barColor by animateColorAsState(
          targetValue = when {
            !active -> EmeraldBorder.copy(alpha = 0.6f)
            strength.score <= 1 -> RubyError
            strength.score == 2 -> AmberWarning
            strength.score == 3 -> EmeraldPrimary
            else -> GoldLight
          },
          animationSpec = tween(220),
          label = "strength_bar",
        )
        Box(
          Modifier
            .weight(1f)
            .height(5.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(barColor)
        )
      }
      Spacer(Modifier.width(6.dp))
      Text(
        text = strength.label.ifEmpty { "Strength" },
        style = MaterialTheme.typography.labelSmall,
        color = when (strength.score) {
          0 -> SageSecondary
          1 -> RubyError
          2 -> AmberWarning
          3 -> EmeraldBright
          else -> GoldLight
        },
        modifier = Modifier.width(56.dp),
        textAlign = TextAlign.End,
      )
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      RequirementChip("8+ chars", strength.hasLength)
      RequirementChip("A-Z", strength.hasUppercase)
      RequirementChip("a-z", strength.hasLowercase)
      RequirementChip("0-9", strength.hasDigit)
      RequirementChip("!@#", strength.hasSymbol)
    }
  }
}

@Composable
private fun RequirementChip(label: String, met: Boolean) {
  val color = if (met) EmeraldBright else SageSecondary.copy(alpha = 0.65f)
  Text(
    text = if (met) "✓ $label" else label,
    style = MaterialTheme.typography.labelSmall,
    color = color,
    maxLines = 1,
  )
}

@Composable
fun BannerNotice(
  message: BannerMessage,
  modifier: Modifier = Modifier,
  onDismiss: (() -> Unit)? = null,
) {
  val (bg, border, accent, icon) = when (message.tone) {
    NoticeTone.INFO -> Quad(EmeraldDeep.copy(alpha = 0.45f), EmeraldPrimary.copy(alpha = 0.6f), EmeraldBright, Icons.Outlined.Info)
    NoticeTone.WARNING -> Quad(AmberContainer.copy(alpha = 0.9f), AmberWarning.copy(alpha = 0.7f), AmberWarning, Icons.Outlined.WarningAmber)
    NoticeTone.ERROR -> Quad(RubyContainer.copy(alpha = 0.9f), RubyError.copy(alpha = 0.7f), RubyError, Icons.Outlined.ErrorOutline)
    NoticeTone.SUCCESS -> Quad(SuccessContainer.copy(alpha = 0.95f), EmeraldBright.copy(alpha = 0.7f), EmeraldBright, Icons.Outlined.CheckCircle)
  }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = bg,
    border = BorderStroke(1.dp, border),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = if (onDismiss != null) 4.dp else 14.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accent,
        modifier = Modifier
          .padding(top = 2.dp)
          .size(20.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = message.title,
          style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
          color = accent,
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = message.body,
          style = MaterialTheme.typography.bodyMedium,
          color = IvoryText.copy(alpha = 0.92f),
        )
      }
      if (onDismiss != null) {
        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = Icons.Outlined.Close,
            contentDescription = stringResource(R.string.cd_close_dialog),
            tint = SageSecondary,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

@Composable
fun PoolBallAvatar(
  avatar: PlayerAvatar,
  size: Dp,
  modifier: Modifier = Modifier,
  selected: Boolean = false,
  onClick: (() -> Unit)? = null,
) {
  val borderColor = if (selected) GoldLight else EmeraldBorder
  val clickableModifier = if (onClick != null) {
    Modifier.clickable(onClick = onClick)
  } else Modifier

  Box(
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .border(if (selected) 2.5.dp else 1.5.dp, borderColor, CircleShape)
      .then(clickableModifier),
    contentAlignment = Alignment.Center,
  ) {
    if (avatar.isImage) {
      Image(
        painter = painterResource(id = R.drawable.img_avatar_champion_1797648253697),
        contentDescription = avatar.displayName,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val radius = this.size.minDimension / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              avatar.primaryColor.copy(alpha = 0.95f),
              avatar.primaryColor,
              Color.Black.copy(alpha = 0.85f),
            ),
            center = Offset(center.x * 0.72f, center.y * 0.65f),
            radius = radius * 1.45f,
          ),
          radius = radius,
          center = center,
        )
        drawCircle(
          color = IvoryText,
          radius = radius * 0.44f,
          center = center,
        )
        drawCircle(
          color = Color.White.copy(alpha = 0.35f),
          radius = radius * 0.16f,
          center = Offset(center.x * 0.65f, center.y * 0.56f),
        )
      }
      Text(
        text = avatar.ballNumber,
        style = MaterialTheme.typography.titleMedium.copy(
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = (size.value * 0.28f).sp,
        ),
        color = ObsidianFelt,
      )
    }
  }
}

@Composable
fun StatTile(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  valueColor: Color = IvoryText,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = DeepBaize,
    border = BorderStroke(1.dp, EmeraldBorder),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge.copy(
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.Bold,
        ),
        color = valueColor,
        maxLines = 1,
      )
      Spacer(Modifier.height(2.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = SageSecondary,
        maxLines = 1,
      )
    }
  }
}
