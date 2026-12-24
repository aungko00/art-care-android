package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.AppLanguage
import com.example.ui.theme.ArtCareLineHeightStyle
import com.example.ui.theme.ArtCarePlatformTextStyle
import com.example.ui.theme.NunitoBodyFamily

@Composable
fun LanguageDropdownButton(
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
    expandedLabel: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }
    val hoverState = rememberHoverPressState(
        baseElevation = 0.dp,
        hoverElevation = 4.dp,
        baseBorderColor = MaterialTheme.colorScheme.outlineVariant,
        hoverBorderColor = MaterialTheme.colorScheme.primary
    )

    Box(modifier = modifier) {
        val isDark = isArtDarkTheme()
        val inkColor = if (isDark) Color(0xFFF0F3F8) else Color(0xFF1A2029)

        Soft3DPillSurface(
            modifier = Modifier
                .hoverScaleAndCursor(hoverState)
                .then(if (expandedLabel) Modifier.heightIn(min = 48.dp) else Modifier.height(48.dp)),
            shape = RoundedCornerShape(50),
            elevation = if (hoverState.isHovered) 8.dp else 6.dp,
            borderWidth = 1.5.dp,
            onClick = { expanded = true },
            rippleColor = inkColor,
            testTag = "language_dropdown_button"
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = com.example.i18n.extraStringsFor(selectedLanguage).languageDesc,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (expandedLabel) selectedLanguage.nativeName else selectedLanguage.shortLabel,
                    style = if (expandedLabel) {
                        MaterialTheme.typography.labelLarge
                    } else {
                        MaterialTheme.typography.labelLarge.copy(
                            fontFamily = NunitoBodyFamily,
                            fontSize = 13.5.sp,
                            lineHeight = 16.sp,
                            platformStyle = ArtCarePlatformTextStyle,
                            lineHeightStyle = ArtCareLineHeightStyle
                        )
                    },
                    color = inkColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = inkColor.copy(alpha = 0.72f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 6.dp,
            modifier = Modifier.testTag("language_dropdown_menu")
        ) {
            AppLanguage.entries.forEach { lang ->
                val isSelected = lang == selectedLanguage
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ) {
                                    Text(
                                        text = lang.shortLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = NunitoBodyFamily,
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp,
                                            platformStyle = ArtCarePlatformTextStyle,
                                            lineHeightStyle = ArtCareLineHeightStyle
                                        ),
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = lang.nativeName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    Text(
                                        text = lang.englishName,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = NunitoBodyFamily,
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp,
                                            platformStyle = ArtCarePlatformTextStyle,
                                            lineHeightStyle = ArtCareLineHeightStyle
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(12.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        onLanguageSelected(lang)
                        expanded = false
                    },
                    modifier = Modifier.testTag("language_option_${lang.code}")
                )
            }
        }
    }
}
