package com.northfield.hearthcycle.data

import com.northfield.hearthcycle.data.ai.NameplateScannerRepository
import com.northfield.hearthcycle.data.billing.BillingRepository
import com.northfield.hearthcycle.domain.model.AppTier
import com.northfield.hearthcycle.domain.model.SystemZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class BillingAndScannerTest {
    @Test
    fun `resolveEffectiveTier unlocks PRO for either Play entitlement or debug preview`() {
        assertEquals(AppTier.FREE, BillingRepository.resolveEffectiveTier(false, false))
        assertEquals(AppTier.PRO, BillingRepository.resolveEffectiveTier(true, false))
        assertEquals(AppTier.PRO, BillingRepository.resolveEffectiveTier(false, true))
        assertEquals(AppTier.PRO, BillingRepository.resolveEffectiveTier(true, true))
    }

    @Test
    fun `extractJsonObject strips markdown fences cleanly`() {
        val raw =
            """
            ```json
            {"manufacturer":"Carrier","modelNumber":"59TP6B"}
            ```
            """.trimIndent()
        val sliced = NameplateScannerRepository.extractJsonObject(raw)
        assertEquals("""{"manufacturer":"Carrier","modelNumber":"59TP6B"}""", sliced)
        assertNull(NameplateScannerRepository.extractJsonObject("no json here"))
    }

    @Test
    fun `offlineFallbackResult provides deterministic realistic specs`() {
        val wh = NameplateScannerRepository.offlineFallbackResult("WATER_HEATER")
        assertEquals(SystemZone.PLUMBING, wh.zone)
        assertEquals("Bradford White", wh.manufacturer)
        assertFalse(wh.usedLiveAi)

        val panel = NameplateScannerRepository.offlineFallbackResult("BREAKER_PANEL")
        assertEquals(SystemZone.SAFETY, panel.zone)
        assertEquals("Square D", panel.manufacturer)
    }
}
