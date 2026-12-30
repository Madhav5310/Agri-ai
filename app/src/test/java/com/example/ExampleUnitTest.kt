package com.example

import com.example.data.local.MandiPrice
import com.example.data.local.PriceTargetAlert
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testMandiPricePerKgConversion() {
    val mandiPrice = MandiPrice(
      id = "mandi_azadpur_wheat",
      cropName = "गेहूं (Wheat)",
      mandiName = "Azadpur APMC",
      state = "Delhi",
      currentPrice = 2450.0,
      priceChange = 50.0,
      trendDescription = "Rising demand",
      aiSuggestion = "Hold"
    )
    val pricePerKg = mandiPrice.currentPrice / 100.0
    assertEquals(24.5, pricePerKg, 0.001)
  }

  @Test
  fun testPriceAlertTriggerCondition() {
    val alert = PriceTargetAlert(
      id = 1,
      cropName = "टमाटर (Tomato)",
      mandiName = "Jaipur Mandi",
      targetPrice = 2000.0,
      condition = "GREATER_THAN_EQUAL"
    )
    val currentPrice = 2200.0
    val isTriggered = if (alert.condition == "GREATER_THAN_EQUAL") {
      currentPrice >= alert.targetPrice
    } else {
      currentPrice <= alert.targetPrice
    }
    assertTrue("Alert condition GREATER_THAN_EQUAL should trigger when price >= target", isTriggered)
  }
}

