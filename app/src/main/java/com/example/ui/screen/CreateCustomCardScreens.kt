package com.example.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.Umbrella
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.BriefEvent
import com.example.data.model.CustomBriefCard
import com.example.data.model.CustomCardCatalog
import com.example.data.model.CustomCardSubject
import com.example.data.model.UserPreferences
import com.example.data.model.WeatherAlertInfo
import com.example.data.model.WeatherForecast
import com.example.domain.AppLocale
import com.example.domain.CustomCardStrings
import com.example.ui.components.BriefingGenerateGifAnimation
import com.example.ui.components.CustomCardWizardBackdrop
import com.example.ui.components.GeneratedCustomBriefCard
import com.example.ui.components.NotesRemindersSubjectThumbnail
import com.example.ui.components.OneUiTopBar
import com.example.ui.components.OutlinedCircleInfoIcon
import com.example.ui.components.VideosSubjectThumbnail
import com.example.ui.components.WizardPillButton
import com.example.ui.components.rememberOneUiSettingsColors
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay

private enum class CustomCardWizardStep {
  SUBJECT,
  ITEMS,
  SCHEDULE,
  VALIDATING,
  PREVIEW,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateCustomCardWizardScreen(
  editingCard: CustomBriefCard?,
  forecast: WeatherForecast?,
  weatherAlerts: List<WeatherAlertInfo> = emptyList(),
  preferences: UserPreferences,
  events: List<BriefEvent>,
  onOpenLimits: () -> Unit,
  onSaveCard: (CustomBriefCard) -> Unit,
  onCancel: () -> Unit,
) {
  var step by remember(editingCard?.id) {
    mutableStateOf(
      if (editingCard != null) CustomCardWizardStep.ITEMS else CustomCardWizardStep.SUBJECT
    )
  }
  var selectedSubject by remember(editingCard?.id) {
    mutableStateOf(editingCard?.subject ?: CustomCardSubject.WEATHER)
  }
  var selectedItems by remember(editingCard?.id) {
    mutableStateOf(
      editingCard?.selectedItems ?: CustomCardCatalog.defaultSelectionFor(CustomCardSubject.WEATHER)
    )
  }
  var selectedSchedule by remember(editingCard?.id) {
    mutableStateOf(
      editingCard?.scheduleLabel ?: CustomCardCatalog.scheduleOptions[0]
    )
  }
  var noteText by remember(editingCard?.id) {
    mutableStateOf(editingCard?.customNoteText.orEmpty())
  }

  val handleBack: () -> Unit = {
    when (step) {
      CustomCardWizardStep.SUBJECT -> onCancel()
      CustomCardWizardStep.ITEMS -> step = CustomCardWizardStep.SUBJECT
      CustomCardWizardStep.SCHEDULE -> step = CustomCardWizardStep.ITEMS
      CustomCardWizardStep.VALIDATING -> step = CustomCardWizardStep.SCHEDULE
      CustomCardWizardStep.PREVIEW -> step = CustomCardWizardStep.SCHEDULE
    }
  }

  BackHandler(onBack = handleBack)

  val draftCard =
    remember(editingCard?.id, selectedSubject, selectedItems, selectedSchedule, noteText) {
      CustomBriefCard(
        id = editingCard?.id ?: "custom_${System.currentTimeMillis()}",
        subject = selectedSubject,
        selectedItems = selectedItems,
        scheduleLabel = selectedSchedule,
        customNoteText = noteText.trim(),
        createdAtEpochMs = editingCard?.createdAtEpochMs ?: System.currentTimeMillis(),
      )
    }

  val isArabic = AppLocale.isArabic(LocalContext.current)

  CustomCardWizardBackdrop {
    Column(modifier = Modifier.fillMaxSize().testTag("create_custom_card_screen")) {
      OneUiTopBar(
        title = if (isArabic) "إنشاء بطاقة مخصصة" else "Create custom card",
        onBack = handleBack,
        actions = {
          if (step == CustomCardWizardStep.SUBJECT) {
            OutlinedCircleInfoIcon(
              onClick = onOpenLimits,
              testTag = "wizard_limits_info_button",
            )
          }
        },
      )

      when (step) {
        CustomCardWizardStep.SUBJECT -> {
          SubjectPickerStep(
            selectedSubject = selectedSubject,
            onSelectSubject = { subj ->
              selectedSubject = subj
              selectedItems = CustomCardCatalog.defaultSelectionFor(subj)
            },
            onCancel = onCancel,
            onNext = { step = CustomCardWizardStep.ITEMS },
          )
        }
        CustomCardWizardStep.ITEMS -> {
          InfoItemsStep(
            subject = selectedSubject,
            selectedItems = selectedItems,
            noteText = noteText,
            onNoteTextChange = { noteText = it },
            onToggleItem = { item ->
              selectedItems =
                if (item in selectedItems) selectedItems - item
                else selectedItems + item
            },
            onCancel = onCancel,
            onNext = { step = CustomCardWizardStep.SCHEDULE },
          )
        }
        CustomCardWizardStep.SCHEDULE -> {
          ScheduleStep(
            subject = selectedSubject,
            selectedItems = selectedItems,
            selectedSchedule = selectedSchedule,
            onSelectSchedule = { selectedSchedule = it },
            onPrevious = { step = CustomCardWizardStep.ITEMS },
            onGenerate = { step = CustomCardWizardStep.VALIDATING },
          )
        }
        CustomCardWizardStep.VALIDATING -> {
          ValidatingStep(
            onValidationComplete = { step = CustomCardWizardStep.PREVIEW },
            onCancel = { step = CustomCardWizardStep.SCHEDULE },
          )
        }
        CustomCardWizardStep.PREVIEW -> {
          PreviewStep(
            card = draftCard,
            forecast = forecast,
            weatherAlerts = weatherAlerts,
            preferences = preferences,
            events = events,
            onCancel = onCancel,
            onDone = { onSaveCard(draftCard) },
          )
        }
      }
    }
  }
}

@Composable
private fun SubjectPickerStep(
  selectedSubject: CustomCardSubject,
  onSelectSubject: (CustomCardSubject) -> Unit,
  onCancel: () -> Unit,
  onNext: () -> Unit,
) {
  val colors = rememberOneUiSettingsColors()
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val previewPainter =
    if (LocalInspectionMode.current) painterResource(R.drawable.img_subject_weather_1798299621396)
    else null

  Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = if (isArabic) "اختر موضوعًا لبطاقتك." else "Choose a subject for your card.",
        fontFamily = headingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        color = colors.textPrimary,
      )
      Text(
        text =
          if (isArabic) "ستعرض بطاقتك محتوى مخصصًا بناءً على اختيارك."
          else "Your card will show content based on what you choose.",
        fontFamily = bodyFont,
        fontSize = 13.5.sp,
        color = colors.textSecondary,
      )
      Spacer(modifier = Modifier.height(4.dp))

      CustomCardSubject.entries.forEach { subject ->
        val isSelected = selectedSubject == subject
        val shape = RoundedCornerShape(22.dp)
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(shape)
              .background(Color.White.copy(alpha = 0.94f))
              .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) colors.accentBlue else colors.cardBorder,
                shape = shape,
              )
              .clickable { onSelectSubject(subject) }
              .padding(14.dp)
              .testTag("subject_card_${subject.name.lowercase()}"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          when (subject) {
            CustomCardSubject.WEATHER -> {
              AsyncImage(
                model = R.drawable.img_subject_weather_1798299621396,
                contentDescription = CustomCardStrings.subjectTitle(subject, isArabic),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(84.dp).clip(RoundedCornerShape(14.dp)),
              )
            }
            CustomCardSubject.HEALTH -> {
              AsyncImage(
                model = R.drawable.img_subject_health_1798441857870,
                contentDescription = CustomCardStrings.subjectTitle(subject, isArabic),
                placeholder =
                  if (LocalInspectionMode.current)
                    painterResource(R.drawable.img_subject_health_1798441857870)
                  else null,
                error =
                  if (LocalInspectionMode.current)
                    painterResource(R.drawable.img_subject_health_1798441857870)
                  else null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(84.dp).clip(RoundedCornerShape(14.dp)),
              )
            }
            CustomCardSubject.VIDEOS -> {
              VideosSubjectThumbnail(modifier = Modifier.size(84.dp))
            }
            CustomCardSubject.NOTES_REMINDERS -> {
              NotesRemindersSubjectThumbnail(modifier = Modifier.size(84.dp))
            }
          }

          Column(
            modifier = Modifier.weight(1f).heightIn(min = 84.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = CustomCardStrings.subjectTitle(subject, isArabic),
                fontFamily = headingFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                color = colors.textPrimary,
              )
              Text(
                text = CustomCardStrings.subjectSubtitle(subject, isArabic),
                fontFamily = bodyFont,
                fontSize = 13.5.sp,
                color = colors.textSecondary,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              SubjectSourceBadge(subject = subject)
            }
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      WizardPillButton(
        text = stringResource(R.string.cancel),
        onClick = onCancel,
        modifier = Modifier.weight(1f),
        testTag = "wizard_subject_cancel",
      )
      WizardPillButton(
        text = stringResource(R.string.next),
        onClick = onNext,
        highlightedBorder = true,
        modifier = Modifier.weight(1f),
        testTag = "wizard_subject_next",
      )
    }
  }
}

@Composable
private fun SubjectSourceBadge(subject: CustomCardSubject) {
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val label = CustomCardStrings.subjectSource(subject, isArabic)
  val (icon, tint) =
    when (subject) {
      CustomCardSubject.WEATHER -> Icons.Outlined.WbSunny to Color(0xFF2EA3F2)
      CustomCardSubject.HEALTH -> Icons.Outlined.DirectionsRun to Color(0xFF1BBF8F)
      CustomCardSubject.VIDEOS -> Icons.Outlined.PlayCircleOutline to Color(0xFFE53935)
      CustomCardSubject.NOTES_REMINDERS -> Icons.Outlined.EditNote to Color(0xFFE58C5E)
    }
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(
      modifier =
        Modifier.size(18.dp).clip(CircleShape).background(tint.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(11.dp),
      )
    }
    Text(
      text = label,
      fontFamily = bodyFont,
      fontSize = 11.5.sp,
      color = Color(0xFF5D6472),
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InfoItemsStep(
  subject: CustomCardSubject,
  selectedItems: List<String>,
  noteText: String,
  onNoteTextChange: (String) -> Unit,
  onToggleItem: (String) -> Unit,
  onCancel: () -> Unit,
  onNext: () -> Unit,
) {
  val colors = rememberOneUiSettingsColors()
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val allOptions = remember(subject) { CustomCardCatalog.optionsFor(subject) }
  val headerTitle =
    if (isArabic) {
      when (subject) {
        CustomCardSubject.WEATHER -> "اختر معلومات الطقس للعرض"
        CustomCardSubject.HEALTH -> "اختر بيانات الصحة للعرض"
        CustomCardSubject.VIDEOS -> "اختر مواضيع الفيديو للعرض"
        CustomCardSubject.NOTES_REMINDERS -> "اختر الملاحظات والتذكيرات للعرض"
      }
    } else {
      when (subject) {
        CustomCardSubject.WEATHER -> "Choose weather information to show"
        CustomCardSubject.HEALTH -> "Choose health information to show"
        CustomCardSubject.VIDEOS -> "Choose video topics to show"
        CustomCardSubject.NOTES_REMINDERS -> "Choose notes & reminders to show"
      }
    }
  val headerSub =
    if (isArabic) {
      when (subject) {
        CustomCardSubject.WEATHER -> "يمكن تضمين هذه العناصر فقط في بطاقة الطقس."
        CustomCardSubject.HEALTH -> "يمكن تضمين هذه المؤشرات فقط في بطاقة الصحة."
        CustomCardSubject.VIDEOS -> "يمكن تضمين هذه المواضيع فقط في بطاقة الفيديو."
        CustomCardSubject.NOTES_REMINDERS -> "أضف أقسام التذكير أو ثبّت ملاحظة مخصصة."
      }
    } else {
      when (subject) {
        CustomCardSubject.WEATHER -> "Only these items can be included in your weather card."
        CustomCardSubject.HEALTH -> "Only these items can be included in your health card."
        CustomCardSubject.VIDEOS -> "Only these topics can be included in your video card."
        CustomCardSubject.NOTES_REMINDERS -> "Include reminder sections or pin a custom note."
      }
    }

  Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = headerTitle,
        fontFamily = headingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        color = colors.textPrimary,
      )
      Text(
        text = headerSub,
        fontFamily = bodyFont,
        fontSize = 13.5.sp,
        color = colors.textSecondary,
      )

      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        allOptions.forEach { option ->
          val selected = option in selectedItems
          val (chipIcon, chipTint) = iconAndColorForOption(option)
          Row(
            modifier =
              Modifier.heightIn(min = 48.dp)
                .clip(CircleShape)
                .background(if (selected) Color(0xFFB3CEFF) else Color.White.copy(alpha = 0.96f))
                .border(
                  1.dp,
                  if (selected) Color(0xFF7AA7FA) else colors.cardBorder,
                  CircleShape,
                )
                .clickable { onToggleItem(option) }
                .padding(start = 10.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
                .testTag("option_chip_${option.lowercase().replace(" ", "_").replace("'", "")}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
          ) {
            Box(
              modifier = Modifier.size(26.dp).clip(CircleShape).background(chipTint),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = chipIcon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp),
              )
            }
            Text(
              text = CustomCardStrings.optionLabel(option, isArabic),
              fontFamily = bodyFont,
              fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
              fontSize = 13.5.sp,
              color = if (selected) Color(0xFF1F5AE0) else colors.textPrimary,
            )
          }
        }
      }

      if (subject == CustomCardSubject.NOTES_REMINDERS) {
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
          value = noteText,
          onValueChange = onNoteTextChange,
          label = { Text(if (isArabic) "ملاحظة مثبتة (اختياري)" else "Pinned note (optional)") },
          placeholder = {
            Text(
              if (isArabic) "مثال: الاتصال بالعيادة الساعة 10 صباحًا"
              else "e.g. Call dentist at 10 am, buy groceries"
            )
          },
          maxLines = 3,
          shape = RoundedCornerShape(16.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = Color.White.copy(alpha = 0.94f),
              unfocusedContainerColor = Color.White.copy(alpha = 0.90f),
              focusedBorderColor = colors.accentBlue,
              unfocusedBorderColor = colors.cardBorder,
              focusedTextColor = colors.textPrimary,
              unfocusedTextColor = colors.textPrimary,
            ),
          modifier = Modifier.fillMaxWidth().testTag("custom_card_note_input"),
        )
      }
    }

    // Bottom selected-chips tray
    if (selectedItems.isNotEmpty()) {
      FlowRow(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.94f))
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        selectedItems.forEach { item ->
          Box(
            modifier =
              Modifier.clip(CircleShape)
                .background(colors.selectedChipBg)
                .padding(horizontal = 12.dp, vertical = 6.dp)
          ) {
            Text(
              text = CustomCardStrings.optionLabel(item, isArabic),
              fontFamily = bodyFont,
              fontWeight = FontWeight.Medium,
              fontSize = 12.5.sp,
              color = colors.selectedChipText,
            )
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      WizardPillButton(
        text = stringResource(R.string.cancel),
        onClick = onCancel,
        modifier = Modifier.weight(1f),
      )
      WizardPillButton(
        text = stringResource(R.string.next),
        onClick = onNext,
        highlightedBorder = true,
        enabled = selectedItems.isNotEmpty(),
        modifier = Modifier.weight(1f),
        testTag = "wizard_items_next",
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScheduleStep(
  subject: CustomCardSubject,
  selectedItems: List<String>,
  selectedSchedule: String,
  onSelectSchedule: (String) -> Unit,
  onPrevious: () -> Unit,
  onGenerate: () -> Unit,
) {
  val colors = rememberOneUiSettingsColors()
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val infoHeading =
    if (isArabic) {
      when (subject) {
        CustomCardSubject.WEATHER -> "معلومات الطقس للعرض"
        CustomCardSubject.HEALTH -> "بيانات الصحة للعرض"
        CustomCardSubject.VIDEOS -> "مواضيع الفيديو للعرض"
        CustomCardSubject.NOTES_REMINDERS -> "الملاحظات والتذكيرات للعرض"
      }
    } else {
      when (subject) {
        CustomCardSubject.WEATHER -> "Weather information to show"
        CustomCardSubject.HEALTH -> "Health information to show"
        CustomCardSubject.VIDEOS -> "Video topics to show"
        CustomCardSubject.NOTES_REMINDERS -> "Notes & reminders to show"
      }
    }

  Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = infoHeading,
        fontFamily = headingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        color = colors.textPrimary,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        selectedItems.forEach { item ->
          Box(
            modifier =
              Modifier.clip(CircleShape)
                .background(Color.White.copy(alpha = 0.85f))
                .border(1.dp, colors.cardBorder, CircleShape)
                .padding(horizontal = 12.dp, vertical = 7.dp)
          ) {
            Text(
              text = CustomCardStrings.optionLabel(item, isArabic),
              fontFamily = bodyFont,
              fontSize = 13.sp,
              color = colors.textSecondary,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = if (isArabic) "اختر وقت عرض هذه البطاقة" else "Choose when to show this card",
        fontFamily = headingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        color = colors.textPrimary,
      )
      Text(
        text =
          if (isArabic) "يمكن عرض بطاقتك حتى مرة واحدة يوميًا."
          else "Your card can be shown up to once per day.",
        fontFamily = bodyFont,
        fontSize = 13.5.sp,
        color = colors.textSecondary,
      )

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        CustomCardCatalog.scheduleOptions.forEach { option ->
          val selected = selectedSchedule == option
          Box(
            modifier =
              Modifier.heightIn(min = 48.dp)
                .clip(CircleShape)
                .background(if (selected) colors.selectedChipBg else Color.White.copy(alpha = 0.94f))
                .border(
                  1.dp,
                  if (selected) colors.accentBlue.copy(alpha = 0.45f) else colors.cardBorder,
                  CircleShape,
                )
                .clickable { onSelectSchedule(option) }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = CustomCardStrings.scheduleLabel(option, isArabic),
              fontFamily = bodyFont,
              fontWeight = FontWeight.Medium,
              fontSize = 14.sp,
              color = if (selected) colors.selectedChipText else colors.textPrimary,
              maxLines = 1,
            )
          }
        }
      }
    }

    // Bottom selected schedule pill bar
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(Color.White.copy(alpha = 0.94f))
          .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
          .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
      Box(
        modifier =
          Modifier.clip(CircleShape)
            .background(colors.selectedChipBg)
            .padding(horizontal = 14.dp, vertical = 7.dp)
      ) {
        Text(
          text = CustomCardStrings.scheduleLabel(selectedSchedule, isArabic),
          fontFamily = bodyFont,
          fontWeight = FontWeight.Medium,
          fontSize = 13.sp,
          color = colors.selectedChipText,
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      WizardPillButton(
        text = stringResource(R.string.previous),
        onClick = onPrevious,
        modifier = Modifier.weight(1f),
      )
      WizardPillButton(
        text = stringResource(R.string.generate),
        onClick = onGenerate,
        glowingGenerate = true,
        modifier = Modifier.weight(1f),
        testTag = "wizard_generate_button",
      )
    }
  }
}

@Composable
private fun ValidatingStep(
  onValidationComplete: () -> Unit,
  onCancel: () -> Unit,
) {
  val colors = rememberOneUiSettingsColors()
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily

  LaunchedEffect(Unit) {
    delay(2100)
    onValidationComplete()
  }

  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Spacer(modifier = Modifier.weight(0.32f))

    Box(
      modifier =
        Modifier.size(216.dp)
          .clip(RoundedCornerShape(32.dp))
          .background(Color.White.copy(alpha = 0.88f))
          .border(1.dp, Color.White, RoundedCornerShape(32.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        val validatingText = if (isArabic) "جارٍ التحقق من الطلب..." else "Validating prompt..."
        BriefingGenerateGifAnimation(
          size = 76.dp,
          contentDescription = validatingText,
        )
        Text(
          text = validatingText,
          fontFamily = headingFont,
          fontWeight = FontWeight.Medium,
          fontSize = 16.sp,
          color = colors.textPrimary,
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = "Generated on-device by the Personal intelligence engine.",
      fontFamily = bodyFont,
      fontSize = 12.5.sp,
      color = colors.textSecondary,
      textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.weight(0.68f))

    WizardPillButton(
      text = stringResource(R.string.cancel),
      onClick = onCancel,
      modifier = Modifier.padding(bottom = 22.dp),
    )
  }
}

@Composable
private fun PreviewStep(
  card: CustomBriefCard,
  forecast: WeatherForecast?,
  weatherAlerts: List<WeatherAlertInfo>,
  preferences: UserPreferences,
  events: List<BriefEvent>,
  onCancel: () -> Unit,
  onDone: () -> Unit,
) {
  val colors = rememberOneUiSettingsColors()
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily

  Column(modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (card.subject == CustomCardSubject.WEATHER) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "Have a good day",
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 30.sp,
          color = colors.textPrimary,
        )
        Text(
          text = "Enjoy the rest of your day.",
          fontFamily = bodyFont,
          fontSize = 16.sp,
          color = colors.textPrimary.copy(alpha = 0.85f),
        )
        Spacer(modifier = Modifier.height(6.dp))
      }
      Text(
        text = CustomCardStrings.cardIntroLine(card.subject, isArabic),
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.5.sp,
        color = colors.textPrimary,
      )
      GeneratedCustomBriefCard(
        card = card,
        forecast = forecast,
        weatherAlerts = weatherAlerts,
        preferences = preferences,
        events = events,
        showEditButton = false,
      )
    }

    Box(
      modifier =
        Modifier.fillMaxWidth()
          .padding(top = 10.dp)
          .clip(CircleShape)
          .background(Color.White.copy(alpha = 0.94f))
          .border(1.dp, colors.cardBorder, CircleShape)
          .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
      Text(
        text = CustomCardStrings.promptPreview(card.scheduleLabel, card.selectedItems, isArabic),
        fontFamily = bodyFont,
        fontSize = 14.sp,
        color = colors.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      WizardPillButton(
        text = stringResource(R.string.cancel),
        onClick = onCancel,
        modifier = Modifier.weight(1f),
      )
      WizardPillButton(
        text = stringResource(R.string.done),
        onClick = onDone,
        highlightedBorder = true,
        modifier = Modifier.weight(1f),
        testTag = "wizard_done_button",
      )
    }
  }
}

private fun iconAndColorForOption(option: String): Pair<ImageVector, Color> =
  when (option) {
    "Current Weather" -> Icons.Outlined.Cloud to Color(0xFF42AEF8)
    "Precipitation probability" -> Icons.Outlined.Umbrella to Color(0xFF34BDF6)
    "7-day forecast" -> Icons.Outlined.CalendarMonth to Color(0xFF3E9BF8)
    "Activity forecasts" -> Icons.Outlined.DirectionsRun to Color(0xFFFF795E)
    "Pollen" -> Icons.Outlined.LocalFlorist to Color(0xFF42DB8B)
    "UV index" -> Icons.Outlined.WbSunny to Color(0xFFFFC133)
    "Humidity" -> Icons.Outlined.WaterDrop to Color(0xFF28CBC3)
    "Wind" -> Icons.Outlined.Air to Color(0xFF7B63F6)
    "Dew point" -> Icons.Outlined.Thermostat to Color(0xFF26CBC4)
    "Pressure" -> Icons.Outlined.Speed to Color(0xFF6B5DF5)
    "Visibility" -> Icons.Outlined.Visibility to Color(0xFF2BBDF2)
    "Sunrise and sunset" -> Icons.Outlined.WbTwilight to Color(0xFFFFC133)
    "Moonrise and moonset" -> Icons.Outlined.DarkMode to Color(0xFF7F62F7)
    "Severe weather alerts" -> Icons.Outlined.WarningAmber to Color(0xFFF65C5C)
    "Yesterday's temperature" -> Icons.Outlined.Thermostat to Color(0xFFFFB52E)
    "Activity", "Steps" -> Icons.Outlined.DirectionsRun to Color(0xFF1BBF8F)
    "Sleep" -> Icons.Outlined.Bedtime to Color(0xFF6F63F5)
    "Nutrition" -> Icons.Outlined.Restaurant to Color(0xFFFF8648)
    "Energy score", "Heart rate" -> Icons.Outlined.FavoriteBorder to Color(0xFFF5586C)
    "Water intake" -> Icons.Outlined.WaterDrop to Color(0xFF32B7F7)
    "Mindfulness" -> Icons.Outlined.SelfImprovement to Color(0xFF49C89A)
    "Finance", "Tech", "Game", "Travel", "Science", "Music", "Sports", "Cooking" ->
      Icons.Outlined.Movie to Color(0xFFE53935)
    "Today's reminders", "Morning checklist" ->
      Icons.Outlined.NotificationsActive to Color(0xFFE58C5E)
    "Upcoming deadlines" -> Icons.Outlined.CalendarMonth to Color(0xFF3E9BF8)
    "Evening wrap-up" -> Icons.Outlined.DarkMode to Color(0xFF7F62F7)
    "Pinned notes", "Quick memo" -> Icons.Outlined.EditNote to Color(0xFFE58C5E)
    else -> Icons.Outlined.CheckCircle to Color(0xFF3474F4)
  }
