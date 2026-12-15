package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fuel.FuelViewModel
import com.example.probe.ProbeTraceViewModel
import com.example.ui.theme.AtrColors
import com.example.ui.theme.LocalAtrColors
import com.example.ui.theme.MyApplicationTheme

private enum class AtrPage {
  HOME,
  MANUAL_CHECK,
  PROBE_TRACE,
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent {
      val systemDark = isSystemInDarkTheme()
      var isDarkTheme by rememberSaveable { mutableStateOf(systemDark) }

      androidx.compose.runtime.SideEffect {
        val mastColor =
          if (isDarkTheme) AndroidColor.rgb(9, 26, 35) else AndroidColor.rgb(16, 45, 58)
        val navStyle =
          if (isDarkTheme) {
            SystemBarStyle.dark(AndroidColor.rgb(13, 29, 38))
          } else {
            SystemBarStyle.light(AndroidColor.WHITE, AndroidColor.rgb(16, 45, 58))
          }
        enableEdgeToEdge(
          statusBarStyle = SystemBarStyle.dark(mastColor),
          navigationBarStyle = navStyle,
        )
      }

      MyApplicationTheme(darkTheme = isDarkTheme) {
        Atr72FuelApp(
          isDarkTheme = isDarkTheme,
          onToggleDarkTheme = { isDarkTheme = !isDarkTheme },
        )
      }
    }
  }
}

@Composable
private fun Atr72FuelApp(
  isDarkTheme: Boolean,
  onToggleDarkTheme: () -> Unit,
  fuelViewModel: FuelViewModel = viewModel(),
  probeViewModel: ProbeTraceViewModel = viewModel(),
) {
  var activePage by rememberSaveable { mutableStateOf(AtrPage.HOME) }

  BackHandler(enabled = activePage != AtrPage.HOME) { activePage = AtrPage.HOME }

  when (activePage) {
    AtrPage.HOME ->
      AtrHomeScreen(
        isDarkTheme = isDarkTheme,
        onManualCheck = { activePage = AtrPage.MANUAL_CHECK },
        onProbeTrace = { activePage = AtrPage.PROBE_TRACE },
      )
    AtrPage.MANUAL_CHECK ->
      FuelNomogramScreen(
        viewModel = fuelViewModel,
        isDarkTheme = isDarkTheme,
        onToggleDarkTheme = onToggleDarkTheme,
      )
    AtrPage.PROBE_TRACE ->
      ProbeTraceScreen(
        viewModel = probeViewModel,
        isDarkTheme = isDarkTheme,
        onToggleDarkTheme = onToggleDarkTheme,
      )
  }
}

@Composable
private fun AtrHomeScreen(
  isDarkTheme: Boolean,
  onManualCheck: () -> Unit,
  onProbeTrace: () -> Unit,
) {
  val colors = LocalAtrColors.current

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = colors.screenBg,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
  ) { innerPadding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(innerPadding).imePadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .background(colors.mastheadBg)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
      ) {
        Text(
          text = "ATR 72 / FUEL INDICATION",
          color = Color.White.copy(alpha = 0.78f),
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.6.sp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = "ATR 72 Fuel Tools",
          color = Color.White,
          fontSize = 32.sp,
          lineHeight = 36.sp,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Select the fuel inspection tool you want to use.",
          color = Color(0xFFD7E5DF),
          fontSize = 15.sp,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = if (isDarkTheme) "Dark hangar theme" else "Light hangar theme",
          color = Color(0xFF9FC0B8),
          fontSize = 12.sp,
        )
      }

      Column(
        modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = "Select a tool",
          color = colors.inkPrimary,
          fontSize = 22.sp,
          fontWeight = FontWeight.Bold,
        )
        AtrToolCard(
          icon = Icons.Rounded.Straighten,
          title = "Quantity Manual Check",
          description =
            "Perform a manual fuel quantity check using the ATR 72 nomogram.",
          colors = colors,
          onClick = onManualCheck,
          testTag = "home_quantity_manual_check",
        )
        AtrToolCard(
          icon = Icons.Rounded.Insights,
          title = "Fuel Probe Trace",
          description =
            "Trace fluctuating fuel indications to the probe, harness, and connector.",
          colors = colors,
          onClick = onProbeTrace,
          testTag = "home_fuel_probe_trace",
        )
      }
    }
  }
}

@Composable
private fun AtrToolCard(
  icon: ImageVector,
  title: String,
  description: String,
  colors: AtrColors,
  onClick: () -> Unit,
  testTag: String,
) {
  Card(
    modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).testTag(testTag),
    colors = CardDefaults.cardColors(containerColor = colors.cardBg),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Box(
        modifier = Modifier.size(54.dp).background(colors.navBarIndicator),
        contentAlignment = Alignment.Center,
      ) {
        Icon(imageVector = icon, contentDescription = title, tint = colors.navBarSelectedInk)
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          color = colors.inkPrimary,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = description,
          color = colors.inkSecondary,
          fontSize = 14.sp,
          lineHeight = 20.sp,
        )
      }
      Text(
        text = "›",
        color = colors.tealAccent,
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}
