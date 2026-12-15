package com.example

import com.example.fuel.DensityUnit
import com.example.fuel.FuelCalculator
import com.example.fuel.ReadingMode
import com.example.probe.ProbeTraceCalculator
import com.example.probe.TankSide
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun `fuel calculator parses chart_data and calculates all modes`() {
    val file =
      listOf(
          File("src/main/assets/chart_data.json"),
          File("app/src/main/assets/chart_data.json"),
        )
        .first { it.exists() }
    val data = file.inputStream().use(FuelCalculator::parseChartData)
    assertEquals(9, data.xTicks.size)
    assertEquals(25, data.yTicks.size)
    assertEquals(29, data.innerCurves.size)
    assertEquals(19, data.outerCurves.size)

    // Outer + roll example (14 cm, 0 deg, 800 kg/m3)
    val outerRes =
      FuelCalculator.calculate(
        data = data,
        mode = ReadingMode.OUTER,
        outerRaw = "14",
        innerRaw = "",
        rollRaw = "0",
        densityRaw = "800",
        densityUnit = DensityUnit.KG_PER_M3,
      )
    assertTrue(outerRes.liters in 2000.0..2800.0)
    assertNotNull(outerRes.kg)

    // Inner + roll mode
    val innerRes =
      FuelCalculator.calculate(
        data = data,
        mode = ReadingMode.INNER,
        outerRaw = "",
        innerRaw = "15",
        rollRaw = "-1",
        densityRaw = "0.80",
        densityUnit = DensityUnit.KG_PER_L,
      )
    assertTrue(innerRes.liters in 500.0..2000.0)

    // Outer + inner pair mode intersection
    val pairRes =
      FuelCalculator.calculate(
        data = data,
        mode = ReadingMode.PAIR,
        outerRaw = "6",
        innerRaw = "20",
        rollRaw = "",
        densityRaw = "0.80",
        densityUnit = DensityUnit.KG_PER_L,
      )
    assertTrue(pairRes.liters in 1000.0..2000.0)
    assertTrue(pairRes.roll in -2.0..2.0)
  }

  @Test
  fun `probe trace calculator identifies PDF example`() {
    val res = ProbeTraceCalculator.calculate("1800", "1350", TankSide.LH)
    assertTrue(res.printed)
    assertTrue(res.matches.isNotEmpty())
    assertEquals("Probe 2", res.matches.first().probeName)
    assertEquals("LH-17QT", res.matches.first().fin)
    assertEquals(null, res.nearestMatch)
  }

  @Test
  fun `probe trace calculator reports nearest probe between printed curves and when unmatched`() {
    val between = ProbeTraceCalculator.calculate("1600", "1200", TankSide.LH)
    assertTrue(!between.printed)
    assertTrue(between.matches.isEmpty())
    assertNotNull(between.nearestMatch)
    assertEquals("Probe 2", between.nearestMatch?.probeName)
    assertEquals("LH-17QT", between.nearestMatch?.fin)
    assertTrue(ProbeTraceCalculator.reason(between).contains("Probe 2"))

    val unmatched = ProbeTraceCalculator.calculate("1800", "1280", TankSide.LH)
    assertTrue(unmatched.printed)
    assertTrue(unmatched.matches.isEmpty())
    assertNotNull(unmatched.nearestMatch)
    assertEquals("Probe 2", unmatched.nearestMatch?.probeName)
    assertTrue(ProbeTraceCalculator.reason(unmatched).contains("Probe 2"))
  }
}
