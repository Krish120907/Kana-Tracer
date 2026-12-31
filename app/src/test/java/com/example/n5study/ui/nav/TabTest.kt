package com.example.n5study.ui.nav

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class TabTest {

    @Test
    fun `five tabs in required order`() {
        val order = listOf("Home", "Learn", "Practice", "Test", "Progress")
        assertEquals(order, Tab.entries.map { it.label })
    }

    @Test
    fun `routes are unique and none collide with settings`() {
        val routes = Tab.entries.map { it.route } + Routes.SETTINGS
        assertEquals(routes.size, routes.toSet().size)
    }

    @Test
    fun `home is the start tab`() {
        assertEquals("home", Tab.HOME.route)
        assertFalse(Routes.SETTINGS == Tab.HOME.route)
    }
}
