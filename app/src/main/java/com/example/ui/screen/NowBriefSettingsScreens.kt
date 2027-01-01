package com.example.ui.screen

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ClockFormat
import com.example.data.model.CustomBriefCard
import com.example.data.model.MAX_CUSTOM_CARDS
import com.example.data.model.TemperatureUnit
import com.example.data.model.ThemeOverride
import com.example.data.model.UserPreferences
import com.example.data.model.WindUnit
import com.example.domain.AppLocale
import com.example.domain.CustomCardStrings
import com.example.domain.localizedLabel
import com.example.ui.components.NowBriefMiniBadge
import com.example.ui.components.OneUiTopBar
import com.example.ui.components.OutlinedCircleInfoIcon
import com.example.ui.components.SettingsSwitchRow
import com.example.ui.components.rememberOneUiSettingsColors
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily

/**
 * Now brief Settings screen with Personal data intelligence intro, Content to include,
 * Show Audio brief button, Expand without unlocking, and Get richer insights section.
 */
@Composable
fun NowBriefSettingsPage(
  preferences: UserPreferences,
  customCardsCount: Int,
  onOpenContentToInclude: () -> Unit,
  onOpenCustomCards: () -> Unit,
  onToggleAudioBriefButton: (Boolean) -> Unit,
  onToggleAllowHealthData: (Boolean) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = rememberOneUiSettingsColors()
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val cardShape = RoundedCornerShape(24.dp)

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(colors.settingsBg)
        .statusBarsPadding()
        .navigationBarsPadding()
        .testTag("now_brief_settings_screen")
  ) {
    OneUiTopBar(title = if (isArabic) "الموجز اليومي" else "Now brief", onBack = onBack)

    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Intro privacy & intelligence copy
      Column(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text =
            if (isArabic) {
              "احصل على موجز مخصص يحتوي على محتوى وإجراءات مقترحة تتغير على مدار اليوم. لاستخدام الموجز اليومي، يجب تفعيل ميزة الذكاء الشخصي للبيانات في الإعدادات. لا تغادر بيانات هذه الميزة هاتفك أبدًا دون موافقتك."
            } else {
              "Get a personalised briefing with suggested content and actions that change throughout the day. To use Now brief, Personal data intelligence must be turned on in Settings. Data for this feature never leaves your phone without your consent."
            },
          fontFamily = bodyFont,
          fontSize = 15.sp,
          lineHeight = 23.sp,
          color = colors.textPrimary.copy(alpha = 0.90f),
        )
        Text(
          text =
            if (isArabic) {
              "يظهر الموجز اليومي في لوحة الحافة للتطبيقات وعلى شاشتك الرئيسية، كما يبقى على الشريط الفوري حتى تنقر لفتحه، ويظهر مجددًا عند توفر محتوى جديد."
            } else {
              "Now brief appears in the Apps edge panel and on your Home screen. Now brief also stays on the Now bar until you tap to open it. It appears again when new content is available."
            },
          fontFamily = bodyFont,
          fontSize = 15.sp,
          lineHeight = 23.sp,
          color = colors.textPrimary.copy(alpha = 0.90f),
        )
        Text(
          text =
            buildAnnotatedString {
              if (isArabic) {
                append("تحقق من ")
                withStyle(
                  SpanStyle(
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                  )
                ) {
                  append("الشروط والأحكام")
                }
                append(" لمعرفة المزيد عن ميزات الذكاء المتقدمة.")
              } else {
                append("Check the ")
                withStyle(
                  SpanStyle(
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                  )
                ) {
                  append("Terms and Conditions")
                }
                append(" for more about Personal intelligence engine features.")
              }
            },
          fontFamily = bodyFont,
          fontSize = 15.sp,
          lineHeight = 23.sp,
          color = colors.textPrimary.copy(alpha = 0.90f),
        )
      }

      // Main grouped white/slate card
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .clip(cardShape)
            .background(colors.cardBg)
            .border(1.dp, colors.cardBorder, cardShape)
      ) {
        SettingsNavRow(
          title = if (isArabic) "المحتوى المضمّن" else "Content to include",
          subtitle = null,
          onClick = onOpenContentToInclude,
          testTag = "settings_content_to_include_row",
        )
        HorizontalDivider(
          color = colors.divider,
          thickness = 0.75.dp,
          modifier = Modifier.padding(horizontal = 20.dp),
        )
        SettingsNavRow(
          title = if (isArabic) "البطاقات المخصصة" else "Custom cards",
          subtitle =
            if (customCardsCount > 0) {
              if (isArabic) "تم إنشاء $customCardsCount من $MAX_CUSTOM_CARDS"
              else "$customCardsCount of $MAX_CUSTOM_CARDS created"
            } else {
              null
            },
          onClick = onOpenCustomCards,
          testTag = "settings_custom_cards_row",
        )
        HorizontalDivider(
          color = colors.divider,
          thickness = 0.75.dp,
          modifier = Modifier.padding(horizontal = 20.dp),
        )
        SettingsSwitchRow(
          title = if (isArabic) "إظهار زر الموجز الصوتي" else "Show Audio brief button",
          checked = preferences.showAudioBriefButton,
          onCheckedChange = onToggleAudioBriefButton,
          testTag = "settings_audio_brief_switch",
        )
      }

      // Get richer insights section
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .clip(cardShape)
            .background(colors.cardBg)
            .border(1.dp, colors.cardBorder, cardShape)
      ) {
        Text(
          text = if (isArabic) "احصل على رؤى أعمق" else "Get richer insights",
          fontFamily = headingFont,
          fontWeight = FontWeight.Medium,
          fontSize = 16.sp,
          color = colors.textPrimary,
          modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 6.dp),
        )
        HorizontalDivider(
          color = colors.divider,
          thickness = 0.75.dp,
          modifier = Modifier.padding(horizontal = 20.dp),
        )
        SettingsSwitchRow(
          title = if (isArabic) "السماح بالوصول إلى بيانات الصحة" else "Allow access to health data",
          checked = preferences.allowHealthData,
          onCheckedChange = onToggleAllowHealthData,
          testTag = "settings_health_data_switch",
        )
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
private fun SettingsNavRow(
  title: String,
  subtitle: String?,
  onClick: () -> Unit,
  testTag: String,
) {
  val colors = rememberOneUiSettingsColors()
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 58.dp)
        .clickable(onClick = onClick)
        .padding(horizontal = 20.dp, vertical = 14.dp)
        .testTag(testTag),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        fontFamily = headingFont,
        fontWeight = FontWeight.Medium,
        fontSize = 16.5.sp,
        color = colors.textPrimary,
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          fontFamily = bodyFont,
          fontSize = 13.sp,
          color = colors.textSecondary,
        )
      }
    }
  }
}

/**
 * Custom cards empty / list screen with (+), (!), and (⋮) actions.
 */
@Composable
fun CustomCardsListScreen(
  customCards: List<CustomBriefCard>,
  onAddCard: () -> Unit,
  onEditCard: (CustomBriefCard) -> Unit,
  onDeleteCard: (String) -> Unit,
  onOpenLimits: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = rememberOneUiSettingsColors()
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val cardShape = RoundedCornerShape(24.dp)
  var showOverflowMenu by remember { mutableStateOf(false) }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(colors.settingsBg)
        .statusBarsPadding()
        .navigationBarsPadding()
        .testTag("custom_cards_list_screen")
  ) {
    OneUiTopBar(
      title = if (isArabic) "البطاقات المخصصة" else "Custom cards",
      onBack = onBack,
      actions = {
        IconButton(
          onClick = {
            if (customCards.size >= MAX_CUSTOM_CARDS) onOpenLimits() else onAddCard()
          },
          modifier = Modifier.size(48.dp).testTag("custom_cards_add_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Add,
            contentDescription = if (isArabic) "إنشاء بطاقة مخصصة" else "Create custom card",
            tint = colors.textPrimary,
            modifier = Modifier.size(24.dp),
          )
        }
        OutlinedCircleInfoIcon(
          onClick = onOpenLimits,
          testTag = "custom_cards_limits_info_button",
        )
        Box {
          IconButton(
            onClick = { showOverflowMenu = true },
            modifier = Modifier.size(48.dp).testTag("custom_cards_more_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.MoreVert,
              contentDescription = if (isArabic) "المزيد من الخيارات" else "More options",
              tint = colors.textPrimary,
              modifier = Modifier.size(22.dp),
            )
          }
          DropdownMenu(
            expanded = showOverflowMenu,
            onDismissRequest = { showOverflowMenu = false },
          ) {
            DropdownMenuItem(
              text = { Text(if (isArabic) "حدود البطاقات المخصصة" else "Custom card limits") },
              onClick = {
                showOverflowMenu = false
                onOpenLimits()
              },
            )
            if (customCards.isNotEmpty()) {
              DropdownMenuItem(
                text = {
                  Text(if (isArabic) "حذف جميع البطاقات المخصصة" else "Delete all custom cards")
                },
                onClick = {
                  showOverflowMenu = false
                  customCards.forEach { onDeleteCard(it.id) }
                },
              )
            }
          }
        }
      },
    )

    if (customCards.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxSize().padding(horizontal = 36.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = if (isArabic) "لا توجد بطاقات مخصصة" else "No custom cards",
            fontFamily = headingFont,
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
          )
          Text(
            text =
              if (isArabic) {
                "أنشئ بطاقات الموجز اليومي الخاصة بك بالمعلومات التي تهمك."
              } else {
                "Create your own Now brief cards with information that's important to you."
              },
            fontFamily = bodyFont,
            fontSize = 14.5.sp,
            lineHeight = 22.sp,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
          )
        }
      }
    } else {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        customCards.forEach { card ->
          val sep = if (isArabic) "، " else ", "
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(cardShape)
                .background(colors.cardBg)
                .border(1.dp, colors.cardBorder, cardShape)
                .clickable { onEditCard(card) }
                .padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 14.dp)
                .testTag("custom_card_item_${card.id}"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = CustomCardStrings.cardTitle(card.subject, isArabic),
                fontFamily = headingFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text =
                  "${CustomCardStrings.subjectSource(card.subject, isArabic)} · ${CustomCardStrings.scheduleLabel(card.scheduleLabel, isArabic)}",
                fontFamily = bodyFont,
                fontSize = 13.sp,
                color = colors.accentBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = card.selectedItems.joinToString(sep) { CustomCardStrings.optionLabel(it, isArabic) },
                fontFamily = bodyFont,
                fontSize = 13.sp,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            IconButton(
              onClick = { onEditCard(card) },
              modifier = Modifier.size(48.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = if (isArabic) "تعديل البطاقة المخصصة" else "Edit custom card",
                tint = colors.textSecondary,
                modifier = Modifier.size(20.dp),
              )
            }
            IconButton(
              onClick = { onDeleteCard(card.id) },
              modifier = Modifier.size(48.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = if (isArabic) "حذف البطاقة المخصصة" else "Delete custom card",
                tint = colors.textSecondary,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }
    }
  }
}

/**
 * Custom card limits screen showing card limit (up to 3) and daily edit policy.
 */
@Composable
fun CustomCardLimitsScreen(
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = rememberOneUiSettingsColors()
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val cardShape = RoundedCornerShape(24.dp)

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(colors.settingsBg)
        .statusBarsPadding()
        .navigationBarsPadding()
        .testTag("custom_card_limits_screen")
  ) {
    OneUiTopBar(
      title = if (isArabic) "حدود البطاقات المخصصة" else "Custom card limits",
      onBack = onBack,
    )

    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .clip(cardShape)
            .background(colors.cardBg)
            .border(1.dp, colors.cardBorder, cardShape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          NowBriefMiniBadge(size = 26.dp)
          Text(
            text = if (isArabic) "عدد البطاقات" else "Number of cards",
            fontFamily = headingFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.5.sp,
            color = colors.textPrimary,
          )
        }
        Text(
          text =
            if (isArabic) {
              "يمكنك إنشاء ما يصل إلى $MAX_CUSTOM_CARDS بطاقات مخصصة في وقت واحد. إذا وصلت إلى الحد الأقصى، يمكنك حذف بطاقة وإنشاء بطاقة جديدة."
            } else {
              "You can create up to $MAX_CUSTOM_CARDS custom cards at one time. If you've reached the limit, you can delete one and create a new one."
            },
          fontFamily = bodyFont,
          fontSize = 15.sp,
          lineHeight = 23.sp,
          color = colors.textPrimary.copy(alpha = 0.88f),
        )
      }

      Column(
        modifier =
          Modifier.fillMaxWidth()
            .clip(cardShape)
            .background(colors.cardBg)
            .border(1.dp, colors.cardBorder, cardShape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          NowBriefMiniBadge(size = 26.dp)
          Text(
            text = if (isArabic) "تعديل البطاقات" else "Editing cards",
            fontFamily = headingFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.5.sp,
            color = colors.textPrimary,
          )
        }
        Text(
          text =
            if (isArabic) {
              "يوجد حد يومي لعدد مرات إنشاء البطاقات المخصصة وتعديلها. إذا وصلت إلى الحد الأقصى، يمكنك المحاولة مجددًا في اليوم التالي."
            } else {
              "There's a limit to how many times you can generate and edit custom cards each day. If you reach the limit, you can try again the next day."
            },
          fontFamily = bodyFont,
          fontSize = 15.sp,
          lineHeight = 23.sp,
          color = colors.textPrimary.copy(alpha = 0.88f),
        )
      }
    }
  }
}

/**
 * Houses all existing Now brief preferences (units, theme override,
 * clock format, user name, card visibility toggles, refresh/cache) under "Content to include".
 */
@Composable
fun ContentToIncludePage(
  preferences: UserPreferences,
  onSetUserName: (String) -> Unit,
  onSetTemperatureUnit: (TemperatureUnit) -> Unit,
  onSetWindUnit: (WindUnit) -> Unit,
  onSetThemeOverride: (ThemeOverride) -> Unit,
  onSetClockFormat: (ClockFormat) -> Unit,
  onTogglePrimaryTip: (Boolean) -> Unit,
  onToggleTempTrendTip: (Boolean) -> Unit,
  onToggleHourTapDetail: (Boolean) -> Unit,
  onToggleShowLocationPin: (Boolean) -> Unit,
  onToggleMorningAlarmCard: (Boolean) -> Unit,
  onToggleContentKey: (String, Boolean) -> Unit,
  onSaveParkingSpot: () -> Unit,
  onClearParkingSpot: () -> Unit,
  onRefreshNow: () -> Unit,
  onClearCache: () -> Unit,
  onPreviewStarter: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = rememberOneUiSettingsColors()
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val cardShape = RoundedCornerShape(24.dp)
  var nameDraft by remember(preferences.userName) { mutableStateOf(preferences.userName) }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(colors.settingsBg)
        .statusBarsPadding()
        .navigationBarsPadding()
        .testTag("content_to_include_screen")
  ) {
    OneUiTopBar(
      title = "Content to include",
      onBack = onBack,
    )

    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = "Choose what appears in your Now Brief.",
        fontFamily = bodyFont,
        fontSize = 14.5.sp,
        color = colors.textSecondary,
        modifier = Modifier.padding(horizontal = 6.dp),
      )

      // 1. Weather & Alerts
      ContentToggleGroupCard(title = "Weather & Alerts", colors = colors, headingFont = headingFont) {
        SettingsSwitchRow(
          "Weather forecast & hourly timeline",
          preferences.showWeatherCard,
          { onToggleContentKey("show_weather_card", it) },
          testTag = "toggle_weather_card",
        )
        HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(horizontal = 20.dp))
        SettingsSwitchRow(
          "Severe weather alerts — location-based",
          preferences.showSevereAlerts,
          { onToggleContentKey("show_severe_alerts", it) },
          testTag = "toggle_severe_alerts",
        )
        HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(horizontal = 20.dp))
        SettingsSwitchRow(
          "Pollen & temperature outlook",
          preferences.showPollenOutlook,
          { onToggleContentKey("show_pollen_outlook", it) },
          testTag = "toggle_pollen_outlook",
        )
      }

      // 2. Health & Wellness
      ContentToggleGroupCard(title = "Health & Wellness", colors = colors, headingFont = headingFont) {
        SettingsSwitchRow(
          "Energy score",
          preferences.showEnergyScore,
          { onToggleContentKey("show_energy_score", it) },
          testTag = "toggle_energy_score",
        )
        HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(horizontal = 20.dp))
        SettingsSwitchRow(
          "Sleep score",
          preferences.showSleepScore,
          { onToggleContentKey("show_sleep_score", it) },
          testTag = "toggle_sleep_score",
        )
        HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(horizontal = 20.dp))
        SettingsSwitchRow(
          "Weekly workout report",
          preferences.showWeeklyWorkout,
          { onToggleContentKey("show_weekly_workout", it) },
          testTag = "toggle_weekly_workout",
        )
        HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(horizontal = 20.dp))
        SettingsSwitchRow(
          "Hydration tracker",
          preferences.showHydrationTracker,
          { onToggleContentKey("show_hydration_tracker", it) },
          testTag = "toggle_hydration_tracker",
        )
      }

      // 3. Schedule & Reminders
      ContentToggleGroupCard(title = "Schedule & Reminders", colors = colors, headingFont = headingFont) {
        SettingsSwitchRow(
          "Calendar events — Today / Tomorrow",
          preferences.showCalendarEvents,
          { onToggleContentKey("show_calendar_events", it) },
          testTag = "toggle_calendar_events",
        )
        HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(horizontal = 20.dp))
        SettingsSwitchRow(
          "Parking spot",
          preferences.showParkingSpot,
          { onToggleContentKey("show_parking_spot", it) },
          testTag = "toggle_parking_spot",
        )
        HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(horizontal = 20.dp))
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onSaveParkingSpot,
            shape = CircleShape,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
          ) {
            Text("Save current spot", color = colors.textPrimary, fontSize = 13.sp, maxLines = 1)
          }
          if (preferences.parkingLabel.isNotBlank()) {
            OutlinedButton(
              onClick = onClearParkingSpot,
              shape = CircleShape,
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Text("Clear", color = colors.textSecondary, fontSize = 13.sp)
            }
          }
        }
      }

      // 4. Home & SmartThings
      ContentToggleGroupCard(title = "Home & SmartThings", colors = colors, headingFont = headingFont) {
        SettingsSwitchRow(
          "Sleep environment — Temperature & Humidity",
          preferences.showSleepEnvironment,
          { onToggleContentKey("show_sleep_environment", it) },
          testTag = "toggle_sleep_environment",
        )
        HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(horizontal = 20.dp))
        SettingsSwitchRow(
          "Home security — Camera status",
          preferences.showHomeSecurity,
          { onToggleContentKey("show_home_security", it) },
          testTag = "toggle_home_security",
        )
      }

      // 5. Personal & Highlights
      ContentToggleGroupCard(title = "Personal & Highlights", colors = colors, headingFont = headingFont) {
        SettingsSwitchRow(
          "Memories",
          preferences.showMemories,
          { onToggleContentKey("show_memories", it) },
          testTag = "toggle_memories",
        )
        HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(horizontal = 20.dp))
        SettingsSwitchRow(
          "News — Day's top headlines",
          preferences.showNewsCard,
          { onToggleContentKey("show_news_card", it) },
          testTag = "toggle_news_card",
        )
      }

      // Name card
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .clip(cardShape)
            .background(colors.cardBg)
            .border(1.dp, colors.cardBorder, cardShape)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          stringResource(R.string.your_name),
          fontFamily = headingFont,
          fontWeight = FontWeight.SemiBold,
          fontSize = 15.5.sp,
          color = colors.textPrimary,
        )
        OutlinedTextField(
          value = nameDraft,
          onValueChange = {
            nameDraft = it
            onSetUserName(it)
          },
          placeholder = {
            Text(stringResource(R.string.enter_your_name), color = colors.textSecondary)
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = colors.accentBlue,
              unfocusedBorderColor = colors.cardBorder,
              focusedTextColor = colors.textPrimary,
              unfocusedTextColor = colors.textPrimary,
            ),
          modifier = Modifier.fillMaxWidth(),
        )
      }

      // Display details
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .clip(cardShape)
            .background(colors.cardBg)
            .border(1.dp, colors.cardBorder, cardShape)
      ) {
        SettingsSwitchRow(
          stringResource(R.string.tip_toggle_primary),
          preferences.showPrimaryTip,
          onTogglePrimaryTip,
        )
        HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(horizontal = 20.dp))
        SettingsSwitchRow(
          stringResource(R.string.tip_toggle_temp_trend),
          preferences.showTempTrendTip,
          onToggleTempTrendTip,
        )
        HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(horizontal = 20.dp))
        SettingsSwitchRow(
          stringResource(R.string.tip_toggle_wind_uv),
          preferences.showHourlyDetailOnTap,
          onToggleHourTapDetail,
        )
        HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(horizontal = 20.dp))
        SettingsSwitchRow(
          stringResource(R.string.tip_toggle_show_location),
          preferences.showLocationPin,
          onToggleShowLocationPin,
        )
        HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(horizontal = 20.dp))
        SettingsSwitchRow(
          "Morning clock alarm",
          preferences.showMorningAlarmCard,
          onToggleMorningAlarmCard,
        )
      }

      // Units & Format
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .clip(cardShape)
            .background(colors.cardBg)
            .border(1.dp, colors.cardBorder, cardShape)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        SegmentedOptionRow(
          stringResource(R.string.settings_temp_unit),
          TemperatureUnit.entries,
          preferences.temperatureUnit,
          { it.symbol },
          onSetTemperatureUnit,
        )
        SegmentedOptionRow(
          stringResource(R.string.settings_wind_unit),
          WindUnit.entries,
          preferences.windUnit,
          { it.localizedLabel(isArabic) },
          onSetWindUnit,
        )
        SegmentedOptionRow(
          stringResource(R.string.settings_time_format),
          ClockFormat.entries,
          preferences.clockFormat,
          { it.localizedLabel(isArabic) },
          onSetClockFormat,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            stringResource(R.string.settings_theme_mode),
            fontFamily = headingFont,
            fontWeight = FontWeight.Medium,
            fontSize = 14.5.sp,
            color = colors.textPrimary,
          )
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ThemeOverride.entries.forEach { option ->
              val selected = preferences.themeOverride == option
              Box(
                modifier =
                  Modifier.weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .background(if (selected) colors.selectedChipBg else colors.settingsBg)
                    .clickable { onSetThemeOverride(option) }
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = option.localizedLabel(isArabic),
                  fontFamily = bodyFont,
                  fontSize = if (isArabic) 11.5.sp else 12.sp,
                  fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                  color = if (selected) colors.selectedChipText else colors.textPrimary,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }

      // Actions
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
          onClick = onRefreshNow,
          shape = CircleShape,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp),
        ) {
          Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp), tint = colors.accentBlue)
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.refresh), color = colors.textPrimary)
        }
        OutlinedButton(
          onClick = onClearCache,
          shape = CircleShape,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp),
        ) {
          Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp), tint = colors.accentBlue)
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.clear_cache), color = colors.textPrimary)
        }
      }

      OutlinedButton(
        onClick = onPreviewStarter,
        shape = CircleShape,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
      ) {
        Text(stringResource(R.string.replay_welcome_screen), color = colors.textPrimary)
      }

      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}

@Composable
private fun <T> SegmentedOptionRow(
  label: String,
  options: List<T>,
  selected: T,
  textOf: (T) -> String,
  onSelect: (T) -> Unit,
) {
  val colors = rememberOneUiSettingsColors()
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      label,
      fontFamily = headingFont,
      fontWeight = FontWeight.Medium,
      fontSize = 14.5.sp,
      color = colors.textPrimary,
    )
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
      options.forEachIndexed { idx, opt ->
        SegmentedButton(
          selected = opt == selected,
          onClick = { onSelect(opt) },
          shape = SegmentedButtonDefaults.itemShape(index = idx, count = options.size),
          colors =
            SegmentedButtonDefaults.colors(
              activeContainerColor = colors.selectedChipBg,
              activeContentColor = colors.selectedChipText,
              inactiveContainerColor = colors.settingsBg,
              inactiveContentColor = colors.textPrimary,
            ),
          label = { Text(textOf(opt), maxLines = 1, fontSize = 12.5.sp) },
        )
      }
    }
  }
}

@Composable
private fun ContentToggleGroupCard(
  title: String,
  colors: com.example.ui.components.OneUiSettingsColors,
  headingFont: FontFamily,
  content: @Composable () -> Unit,
) {
  val cardShape = RoundedCornerShape(24.dp)
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = title,
      fontFamily = headingFont,
      fontWeight = FontWeight.SemiBold,
      fontSize = 14.sp,
      color = colors.textSecondary,
      modifier = Modifier.padding(horizontal = 10.dp),
    )
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(cardShape)
          .background(colors.cardBg)
          .border(1.dp, colors.cardBorder, cardShape),
    ) {
      content()
    }
  }
}
