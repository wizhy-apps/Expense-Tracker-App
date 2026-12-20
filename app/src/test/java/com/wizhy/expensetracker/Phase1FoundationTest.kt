package com.wizhy.expensetracker

import com.wizhy.expensetracker.ui.navigation.WizhyDestination
import com.wizhy.expensetracker.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class Phase1FoundationTest {

    @Test
    fun themeModeFromStored_defaultsToLightWhenNullOrInvalid() {
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStored(null))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStored("UNKNOWN"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromStored("DARK"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStored("SYSTEM"))
    }

    @Test
    fun bottomNavigation_hasFourPrimaryDestinations() {
        assertEquals(4, WizhyDestination.bottomNavItems.size)
        assertEquals(
            listOf("home", "statistics", "budget", "settings"),
            WizhyDestination.bottomNavItems.map { it.route },
        )
    }

    @Test
    fun appErrorHandler_reportsAndClearsErrors() {
        val handler = AppErrorHandler()
        assertNull(handler.errorMessage.value)

        handler.reportError("Database error")
        assertEquals("Database error", handler.errorMessage.value)

        handler.clearError()
        assertNull(handler.errorMessage.value)
    }
}
