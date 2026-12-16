package id.amma.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppNavigatorTest {
    @Test
    fun navigationMaintainsBackStackAndNotifiesRouteChange() {
        var routeChangeCount = 0
        val navigator = AppNavigator(onRouteChanged = { routeChangeCount++ })

        assertEquals(AmmaDestination.Tab(MainTab.MAP), navigator.currentDestination.value)
        assertFalse(navigator.canHandleBack())

        navigator.navigate(AmmaDestination.SurahDetail(0))
        navigator.navigate(AmmaDestination.Mission(0, MissionStep.EXPLORE))
        assertTrue(navigator.canHandleBack())
        assertEquals(2, routeChangeCount)

        navigator.stepMissionBackward(navigator.currentDestination.value as AmmaDestination.Mission)
        assertEquals(AmmaDestination.SurahDetail(0), navigator.currentDestination.value)

        assertTrue(navigator.popBack())
        assertEquals(AmmaDestination.Tab(MainTab.MAP), navigator.currentDestination.value)
        assertFalse(navigator.canHandleBack())
    }

    @Test
    fun mushafTabBackReturnsToMapTab() {
        val navigator = AppNavigator()
        navigator.switchTab(MainTab.MUSHAF)
        assertEquals(AmmaDestination.Tab(MainTab.MUSHAF), navigator.currentDestination.value)
        assertTrue(navigator.canHandleBack())

        assertTrue(navigator.popBack())
        assertEquals(AmmaDestination.Tab(MainTab.MAP), navigator.currentDestination.value)
    }
}
