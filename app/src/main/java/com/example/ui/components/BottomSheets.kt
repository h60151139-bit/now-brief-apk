package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ClockFormat
import com.example.data.model.LocationInfo
import com.example.data.model.TemperatureUnit
import com.example.data.model.ThemeOverride
import com.example.data.model.UserPreferences
import com.example.data.model.WeatherForecast
import com.example.data.model.WindUnit
import com.example.domain.AppLocale
import com.example.domain.BriefingGenerator
import com.example.domain.WeatherCodeMapper
import com.example.domain.formatLocalized
import com.example.domain.localizedAdmin1
import com.example.domain.localizedCountry
import com.example.domain.localizedDayLabel
import com.example.domain.localizedDisplayLabel
import com.example.domain.localizedLabel
import com.example.domain.localizedName
import com.example.domain.localizedShortLabel
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalBriefPalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSelectorSheet(
  activeLocation: LocationInfo,
  savedLocations: List<LocationInfo>,
  searchQuery: String,
  searchResults: List<LocationInfo>,
  isSearching: Boolean,
  isLocatingGps: Boolean,
  onSearchQueryChange: (String) -> Unit,
  onClearSearch: () -> Unit,
  onSelectLocation: (LocationInfo) -> Unit,
  onRemoveLocation: (LocationInfo) -> Unit,
  onRequestGps: () -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalBriefPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.sheetSurface,
    contentColor = palette.textPrimary,
    scrimColor = Color.Black.copy(alpha = 0.62f),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.locations_sheet_title),
          style = MaterialTheme.typography.titleLarge,
          color = palette.textPrimary,
        )
        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = Icons.Outlined.Close,
            contentDescription = stringResource(R.string.cd_close),
            tint = palette.textMuted,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder = {
          Text(
            text = stringResource(R.string.search_city_hint),
            color = palette.textMuted,
            fontFamily = if (AppLocale.isArabic(LocalContext.current)) FontFamily.SansSerif else InterFontFamily,
          )
        },
        leadingIcon = {
          Icon(Icons.Outlined.Search, contentDescription = null, tint = palette.textMuted)
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = onClearSearch) {
              Icon(
                Icons.Outlined.Close,
                contentDescription = stringResource(R.string.cd_close),
                tint = palette.textMuted,
              )
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.learnHowAccent,
            unfocusedBorderColor = palette.cardBorder,
            focusedContainerColor = palette.cardSurface.copy(alpha = 0.55f),
            unfocusedContainerColor = palette.cardSurface.copy(alpha = 0.45f),
            focusedTextColor = palette.textPrimary,
            unfocusedTextColor = palette.textPrimary,
            cursorColor = palette.learnHowAccent,
          ),
        modifier = Modifier.fillMaxWidth().testTag("city_search_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))

      // GPS current location action row
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(palette.cardSurface.copy(alpha = 0.65f))
            .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp))
            .clickable(enabled = !isLocatingGps) { onRequestGps() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("use_gps_button"),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (isLocatingGps) {
          CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.dp,
            color = palette.learnHowAccent,
          )
        } else {
          Icon(
            imageVector = Icons.Outlined.MyLocation,
            contentDescription = stringResource(R.string.cd_use_gps),
            tint = palette.learnHowAccent,
            modifier = Modifier.size(20.dp),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
          text = stringResource(R.string.use_current_location),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = palette.textPrimary,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      val showingSearch = searchQuery.trim().length >= 2
      if (showingSearch) {
        Text(
          text = stringResource(R.string.search_results),
          style = MaterialTheme.typography.labelMedium,
          color = palette.textMuted,
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (isSearching) {
          Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator(
              modifier = Modifier.size(26.dp),
              color = palette.learnHowAccent,
              strokeWidth = 2.5.dp,
            )
          }
        } else if (searchResults.isEmpty()) {
          Text(
            text = stringResource(R.string.no_cities_found),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMuted,
            modifier = Modifier.padding(vertical = 20.dp),
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(searchResults, key = { it.id }) { city ->
              CityRow(
                location = city,
                isActive = city.id == activeLocation.id,
                canDelete = false,
                onClick = {
                  onSelectLocation(city)
                  onClearSearch()
                  onDismiss()
                },
                onDelete = {},
              )
            }
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (savedLocations.isNotEmpty()) {
            item {
              Text(
                text = stringResource(R.string.saved_locations),
                style = MaterialTheme.typography.labelMedium,
                color = palette.textMuted,
                modifier = Modifier.padding(bottom = 4.dp),
              )
            }
            items(savedLocations, key = { "saved_${it.id}" }) { city ->
              CityRow(
                location = city,
                isActive = city.id == activeLocation.id,
                canDelete = savedLocations.size > 1,
                onClick = {
                  onSelectLocation(city)
                  onDismiss()
                },
                onDelete = { onRemoveLocation(city) },
              )
            }
          }

          val suggestions =
            LocationInfo.SuggestedCities.filter { s -> savedLocations.none { it.id == s.id } }
          if (suggestions.isNotEmpty()) {
            item {
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = stringResource(R.string.popular_cities),
                style = MaterialTheme.typography.labelMedium,
                color = palette.textMuted,
                modifier = Modifier.padding(bottom = 4.dp),
              )
            }
            items(suggestions, key = { "sug_${it.id}" }) { city ->
              CityRow(
                location = city,
                isActive = city.id == activeLocation.id,
                canDelete = false,
                onClick = {
                  onSelectLocation(city)
                  onDismiss()
                },
                onDelete = {},
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CityRow(
  location: LocationInfo,
  isActive: Boolean,
  canDelete: Boolean,
  onClick: () -> Unit,
  onDelete: () -> Unit,
) {
  val palette = LocalBriefPalette.current
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val shape = RoundedCornerShape(16.dp)
  val cityName = location.localizedName(isArabic)
  val adminName = location.localizedAdmin1(isArabic)
  val countryName = location.localizedCountry(isArabic)
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 52.dp)
        .clip(shape)
        .background(if (isActive) palette.selectedHourBg else palette.cardSurface.copy(alpha = 0.42f))
        .border(
          width = 1.dp,
          color = if (isActive) palette.selectedHourBorder else palette.cardBorder,
          shape = shape,
        )
        .clickable { onClick() }
        .padding(start = 14.dp, end = if (canDelete) 4.dp else 14.dp, top = 8.dp, bottom = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = if (location.isGps) Icons.Outlined.MyLocation else Icons.Outlined.LocationOn,
      contentDescription = null,
      tint = if (isActive) palette.learnHowAccent else palette.textMuted,
      modifier = Modifier.size(18.dp),
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = cityName,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = palette.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      val subtitle =
        listOfNotNull(
            adminName?.takeIf { it.isNotBlank() && it != cityName },
            countryName.takeIf { it.isNotBlank() },
          )
          .joinToString(if (isArabic) "، " else ", ")
      if (subtitle.isNotBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = palette.textMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    if (isActive) {
      Icon(
        imageVector = Icons.Outlined.Check,
        contentDescription = null,
        tint = palette.learnHowAccent,
        modifier = Modifier.size(18.dp),
      )
    }
    if (canDelete) {
      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = stringResource(R.string.cd_remove_city, cityName),
          tint = palette.textMuted,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
  preferences: UserPreferences,
  onSetUserName: (String) -> Unit,
  onPreviewStarter: () -> Unit,
  onSetTemperatureUnit: (TemperatureUnit) -> Unit,
  onSetWindUnit: (WindUnit) -> Unit,
  onSetThemeOverride: (ThemeOverride) -> Unit,
  onSetClockFormat: (ClockFormat) -> Unit,
  onRefreshNow: () -> Unit,
  onClearCache: () -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalBriefPalette.current
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var nameDraft by remember(preferences.userName) { mutableStateOf(preferences.userName) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.sheetSurface,
    contentColor = palette.textPrimary,
    scrimColor = Color.Black.copy(alpha = if (palette.isLight) 0.32f else 0.62f),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 30.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.settings_title),
          style = MaterialTheme.typography.titleLarge,
          color = palette.textPrimary,
        )
        IconButton(onClick = onDismiss) {
          Icon(
            Icons.Outlined.Close,
            contentDescription = stringResource(R.string.cd_close),
            tint = palette.textMuted,
          )
        }
      }

      // Display name for personalized starter greeting
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.your_name),
          style = MaterialTheme.typography.titleSmall,
          color = palette.textSecondary,
        )
        OutlinedTextField(
          value = nameDraft,
          onValueChange = {
            nameDraft = it
            onSetUserName(it)
          },
          placeholder = { Text(stringResource(R.string.auto_detected_name_hint)) },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = palette.learnHowAccent,
              unfocusedBorderColor = palette.cardBorder,
              focusedTextColor = palette.textPrimary,
              unfocusedTextColor = palette.textPrimary,
              cursorColor = palette.learnHowAccent,
            ),
          modifier = Modifier.fillMaxWidth().testTag("settings_name_input"),
        )
      }

      // Theme override selector (Auto, Morning, Afternoon, Evening, Night)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.settings_theme_mode),
          style = MaterialTheme.typography.titleSmall,
          color = palette.textSecondary,
        )
        androidx.compose.foundation.layout.FlowRow(
          modifier = Modifier.fillMaxWidth().testTag("theme_mode_selector"),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ThemeOverride.entries.forEach { mode ->
            val selected = preferences.themeOverride == mode
            Box(
              modifier =
                Modifier.heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(
                    if (selected) palette.learnHowAccent.copy(alpha = 0.24f)
                    else palette.cardSurface.copy(alpha = 0.45f)
                  )
                  .border(
                    width = 1.dp,
                    color =
                      if (selected) palette.learnHowAccent.copy(alpha = 0.65f)
                      else palette.cardBorder,
                    shape = RoundedCornerShape(14.dp),
                  )
                  .clickable { onSetThemeOverride(mode) }
                  .padding(horizontal = 14.dp, vertical = 10.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = mode.localizedLabel(isArabic),
                color = if (selected) palette.textPrimary else palette.textMuted,
                fontFamily = headingFont,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 13.sp,
                maxLines = 1,
              )
            }
          }
        }
      }

      // Temperature unit
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.settings_temp_unit),
          style = MaterialTheme.typography.titleSmall,
          color = palette.textSecondary,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().testTag("temp_unit_selector")) {
          TemperatureUnit.entries.forEachIndexed { idx, unit ->
            SegmentedButton(
              shape = SegmentedButtonDefaults.itemShape(idx, TemperatureUnit.entries.size),
              onClick = { onSetTemperatureUnit(unit) },
              selected = preferences.temperatureUnit == unit,
              colors =
                SegmentedButtonDefaults.colors(
                  activeContainerColor = palette.learnHowAccent.copy(alpha = 0.24f),
                  activeContentColor = palette.textPrimary,
                  inactiveContainerColor = Color.Transparent,
                  inactiveContentColor = palette.textMuted,
                  activeBorderColor = palette.learnHowAccent.copy(alpha = 0.55f),
                  inactiveBorderColor = palette.cardBorder,
                ),
            ) {
              Text(
                if (unit == TemperatureUnit.CELSIUS) {
                  if (isArabic) "مئوية (°C)" else "Celsius (°C)"
                } else {
                  if (isArabic) "فهرنهايت (°F)" else "Fahrenheit (°F)"
                },
                maxLines = 1,
              )
            }
          }
        }
      }

      // Wind unit & Clock format
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = stringResource(R.string.settings_wind_unit),
            style = MaterialTheme.typography.titleSmall,
            color = palette.textSecondary,
          )
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            WindUnit.entries.forEachIndexed { idx, unit ->
              SegmentedButton(
                shape = SegmentedButtonDefaults.itemShape(idx, WindUnit.entries.size),
                onClick = { onSetWindUnit(unit) },
                selected = preferences.windUnit == unit,
                colors =
                  SegmentedButtonDefaults.colors(
                    activeContainerColor = palette.learnHowAccent.copy(alpha = 0.24f),
                    activeContentColor = palette.textPrimary,
                    inactiveContainerColor = Color.Transparent,
                    inactiveContentColor = palette.textMuted,
                    activeBorderColor = palette.learnHowAccent.copy(alpha = 0.55f),
                    inactiveBorderColor = palette.cardBorder,
                  ),
              ) {
                Text(unit.localizedLabel(isArabic), fontSize = 12.sp, maxLines = 1)
              }
            }
          }
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = stringResource(R.string.settings_time_format),
            style = MaterialTheme.typography.titleSmall,
            color = palette.textSecondary,
          )
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            ClockFormat.entries.forEachIndexed { idx, fmt ->
              SegmentedButton(
                shape = SegmentedButtonDefaults.itemShape(idx, ClockFormat.entries.size),
                onClick = { onSetClockFormat(fmt) },
                selected = preferences.clockFormat == fmt,
                colors =
                  SegmentedButtonDefaults.colors(
                    activeContainerColor = palette.learnHowAccent.copy(alpha = 0.24f),
                    activeContentColor = palette.textPrimary,
                    inactiveContainerColor = Color.Transparent,
                    inactiveContentColor = palette.textMuted,
                    activeBorderColor = palette.learnHowAccent.copy(alpha = 0.55f),
                    inactiveBorderColor = palette.cardBorder,
                  ),
              ) {
                Text(fmt.localizedShortLabel(isArabic), fontSize = 12.sp, maxLines = 1)
              }
            }
          }
        }
      }

      HorizontalDivider(color = palette.cardDivider)

      // Offline cache actions
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = {
            onRefreshNow()
            onDismiss()
          },
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("refresh_forecast_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(
            Icons.Outlined.Refresh,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = palette.learnHowAccent,
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.refresh), color = palette.textPrimary, maxLines = 1)
        }
        OutlinedButton(
          onClick = {
            onClearCache()
            onDismiss()
          },
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("clear_cache_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text(
            text = stringResource(R.string.clear_cache),
            color = palette.textSecondary,
            maxLines = 1,
          )
        }
      }

      OutlinedButton(
        onClick = {
          onDismiss()
          onPreviewStarter()
        },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("show_welcome_button"),
        shape = RoundedCornerShape(14.dp),
      ) {
        Text(
          text = stringResource(R.string.show_welcome_screen),
          color = palette.learnHowAccent,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnHowCustomizeSheet(
  preferences: UserPreferences,
  onTogglePrimaryTip: (Boolean) -> Unit,
  onToggleTempTrendTip: (Boolean) -> Unit,
  onToggleHourTapDetail: (Boolean) -> Unit,
  onToggleShowLocationPin: (Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalBriefPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.sheetSurface,
    contentColor = palette.textPrimary,
    scrimColor = Color.Black.copy(alpha = 0.62f),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 30.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.learn_how_title),
          style = MaterialTheme.typography.titleLarge,
          color = palette.textPrimary,
        )
        IconButton(onClick = onDismiss) {
          Icon(
            Icons.Outlined.Close,
            contentDescription = stringResource(R.string.cd_close),
            tint = palette.textMuted,
          )
        }
      }

      Text(
        text = stringResource(R.string.learn_how_intro),
        style = MaterialTheme.typography.bodyMedium,
        color = palette.textMuted,
      )

      Spacer(modifier = Modifier.height(4.dp))

      PreferenceToggleRow(
        title = stringResource(R.string.tip_toggle_primary),
        checked = preferences.showPrimaryTip,
        onCheckedChange = onTogglePrimaryTip,
      )
      PreferenceToggleRow(
        title = stringResource(R.string.tip_toggle_temp_trend),
        checked = preferences.showTempTrendTip,
        onCheckedChange = onToggleTempTrendTip,
      )
      PreferenceToggleRow(
        title = stringResource(R.string.tip_toggle_wind_uv),
        checked = preferences.showHourlyDetailOnTap,
        onCheckedChange = onToggleHourTapDetail,
      )
      PreferenceToggleRow(
        title = stringResource(R.string.tip_toggle_show_location),
        checked = preferences.showLocationPin,
        onCheckedChange = onToggleShowLocationPin,
      )
    }
  }
}

@Composable
private fun PreferenceToggleRow(
  title: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  val palette = LocalBriefPalette.current
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 52.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(palette.cardSurface.copy(alpha = 0.50f))
        .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp))
        .clickable { onCheckedChange(!checked) }
        .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
      color = palette.textPrimary,
      modifier = Modifier.weight(1f).padding(end = 12.dp),
    )
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = palette.bgBottom,
          checkedTrackColor = palette.learnHowAccent,
        ),
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtendedOutlookSheet(
  forecast: WeatherForecast,
  preferences: UserPreferences,
  onDismiss: () -> Unit,
) {
  val palette = LocalBriefPalette.current
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val today = forecast.daily.firstOrNull()

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.sheetSurface,
    contentColor = palette.textPrimary,
    scrimColor = Color.Black.copy(alpha = 0.62f),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 30.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = stringResource(R.string.outlook_title),
            style = MaterialTheme.typography.titleLarge,
            color = palette.textPrimary,
          )
          Text(
            text = forecast.location.localizedDisplayLabel(isArabic),
            style = MaterialTheme.typography.bodySmall,
            color = palette.textMuted,
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(
            Icons.Outlined.Close,
            contentDescription = stringResource(R.string.cd_close),
            tint = palette.textMuted,
          )
        }
      }

      // Today's quick conditions grid
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlookMetricTile(
          icon = Icons.Outlined.Thermostat,
          label = stringResource(R.string.feels_like_label),
          value = preferences.temperatureUnit.formatShort(forecast.currentApparentTempC, true),
          modifier = Modifier.weight(1f),
        )
        OutlookMetricTile(
          icon = Icons.Outlined.WaterDrop,
          label = stringResource(R.string.humidity_label),
          value = "${forecast.currentHumidityPercent}%",
          modifier = Modifier.weight(1f),
        )
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlookMetricTile(
          icon = Icons.Outlined.Air,
          label = stringResource(R.string.wind_label),
          value = preferences.windUnit.formatLocalized(forecast.currentWindSpeedKmh, isArabic),
          modifier = Modifier.weight(1f),
        )
        OutlookMetricTile(
          icon = Icons.Outlined.WbSunny,
          label = stringResource(R.string.peak_uv_label),
          value = today?.let { AppLocale.formatDecimal1(it.uvIndexMax) } ?: "—",
          modifier = Modifier.weight(1f),
        )
      }

      if (today != null && today.sunriseIso.isNotBlank() && today.sunsetIso.isNotBlank()) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(palette.cardSurface.copy(alpha = 0.55f))
              .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp))
              .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SunTimePair(
            stringResource(R.string.sunrise_label),
            formatIsoClock(today.sunriseIso, preferences.clockFormat),
          )
          Icon(
            imageVector = Icons.Outlined.WbTwilight,
            contentDescription = null,
            tint = palette.learnHowAccent,
            modifier = Modifier.size(22.dp),
          )
          SunTimePair(
            stringResource(R.string.sunset_label),
            formatIsoClock(today.sunsetIso, preferences.clockFormat),
          )
        }
      }

      // 7-day forecast card
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.cardSurface.copy(alpha = 0.55f))
            .border(1.dp, palette.cardBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        forecast.daily.take(7).forEachIndexed { idx, day ->
          if (idx > 0) {
            HorizontalDivider(thickness = 0.75.dp, color = palette.cardDivider.copy(alpha = 0.6f))
          }
          val localizedCond =
            WeatherCodeMapper.mapToLabel(day.weatherCode, isDay = true, isArabic = isArabic)
          val localizedDay = localizedDayLabel(day.dateIso, idx == 0, day.dayLabel, isArabic)
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = localizedDay,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              color = palette.textPrimary,
              modifier = Modifier.width(62.dp),
            )
            WeatherGlyphIcon(
              glyph = day.glyph,
              contentDescription = localizedCond,
              size = 24.dp,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text =
                if (day.precipitationProbabilityMax >= 20) {
                  if (isArabic) "${day.precipitationProbabilityMax}% أمطار"
                  else "${day.precipitationProbabilityMax}% rain"
                } else {
                  localizedCond
                },
              style = MaterialTheme.typography.bodySmall,
              color = if (day.precipitationProbabilityMax >= 20) palette.learnHowAccent else palette.textMuted,
              modifier = Modifier.weight(1f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = preferences.temperatureUnit.formatShort(day.minTempC, false),
              style = MaterialTheme.typography.bodyMedium,
              color = palette.textMuted,
              modifier = Modifier.width(38.dp),
            )
            Text(
              text = preferences.temperatureUnit.formatShort(day.maxTempC, false),
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = palette.textPrimary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun OutlookMetricTile(
  icon: ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  val palette = LocalBriefPalette.current
  val fontFamily =
    if (AppLocale.isArabic(LocalContext.current)) FontFamily.SansSerif else PlusJakartaSansFontFamily
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(palette.cardSurface.copy(alpha = 0.55f))
        .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp))
        .padding(horizontal = 14.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(icon, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(16.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text(label, style = MaterialTheme.typography.labelMedium, color = palette.textMuted)
    }
    Text(
      text = value,
      fontFamily = fontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 18.sp,
      color = palette.textPrimary,
    )
  }
}

@Composable
private fun SunTimePair(label: String, value: String) {
  val palette = LocalBriefPalette.current
  val fontFamily =
    if (AppLocale.isArabic(LocalContext.current)) FontFamily.SansSerif else PlusJakartaSansFontFamily
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      value,
      fontFamily = fontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 15.sp,
      color = palette.textPrimary,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BriefInfoSheet(
  forecast: WeatherForecast?,
  localTimeFormatted: String?,
  onDismiss: () -> Unit,
) {
  val palette = LocalBriefPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.sheetSurface,
    contentColor = palette.textPrimary,
    scrimColor = Color.Black.copy(alpha = 0.62f),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 30.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.info_title),
          style = MaterialTheme.typography.titleLarge,
          color = palette.textPrimary,
        )
        IconButton(onClick = onDismiss) {
          Icon(
            Icons.Outlined.Close,
            contentDescription = stringResource(R.string.cd_close),
            tint = palette.textMuted,
          )
        }
      }

      InfoDetailRow(
        stringResource(R.string.info_source_label),
        stringResource(R.string.info_source_value),
      )
      if (forecast != null) {
        InfoDetailRow(
          stringResource(R.string.info_status_label),
          if (forecast.isFromCache) stringResource(R.string.status_cached)
          else stringResource(R.string.status_live),
        )
        if (!localTimeFormatted.isNullOrBlank()) {
          InfoDetailRow(
            stringResource(R.string.info_local_time_label),
            "$localTimeFormatted (${forecast.timezoneId})",
          )
        }
        InfoDetailRow(
          stringResource(R.string.info_coords_label),
          String.format(
            Locale.US,
            "%.4f°, %.4f°",
            forecast.location.latitude,
            forecast.location.longitude,
          ),
        )
        InfoDetailRow(
          stringResource(R.string.info_updated_label),
          SimpleDateFormat("MMM d, h:mm a", AppLocale.displayLocale(LocalContext.current))
            .format(Date(forecast.fetchedAtEpochMs)),
        )
      }

      Spacer(modifier = Modifier.height(6.dp))
      TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
        Text(stringResource(R.string.done), color = palette.learnHowAccent)
      }
    }
  }
}

@Composable
private fun InfoDetailRow(label: String, value: String) {
  val palette = LocalBriefPalette.current
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(palette.cardSurface.copy(alpha = 0.45f))
        .border(1.dp, palette.cardBorder, RoundedCornerShape(14.dp))
        .padding(horizontal = 14.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
    Text(value, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
  }
}

private fun formatIsoClock(iso: String, format: ClockFormat): String {
  val tIdx = iso.indexOf('T')
  if (tIdx < 0 || iso.length < tIdx + 6) return "—"
  val hour = iso.substring(tIdx + 1, tIdx + 3).toIntOrNull() ?: return "—"
  val minute = iso.substring(tIdx + 4, tIdx + 6).toIntOrNull() ?: 0
  return BriefingGenerator.formatHourWithMinutes(hour, minute, format)
}
