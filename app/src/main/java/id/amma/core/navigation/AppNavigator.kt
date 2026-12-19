package id.amma.core.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppNavigator(
    private val onRouteChanged: () -> Unit = {},
) {
    private val _backStack = MutableStateFlow<List<AmmaDestination>>(
        listOf(AmmaDestination.Tab(MainTab.MAP))
    )
    val backStack: StateFlow<List<AmmaDestination>> = _backStack.asStateFlow()

    private val _currentDestination = MutableStateFlow<AmmaDestination>(
        AmmaDestination.Tab(MainTab.MAP)
    )
    val currentDestination: StateFlow<AmmaDestination> = _currentDestination.asStateFlow()

    private fun commitStack(stack: List<AmmaDestination>) {
        val safeStack = if (stack.isEmpty()) listOf(AmmaDestination.Tab(MainTab.MAP)) else stack
        _backStack.value = safeStack
        _currentDestination.value = safeStack.last()
    }

    fun navigate(destination: AmmaDestination) {
        onRouteChanged()
        commitStack(_backStack.value + destination)
    }

    fun replaceTop(destination: AmmaDestination) {
        onRouteChanged()
        val current = _backStack.value
        val next = if (current.isNotEmpty()) current.dropLast(1) + destination else listOf(destination)
        commitStack(next)
    }

    fun switchTab(tab: MainTab) {
        onRouteChanged()
        commitStack(listOf(AmmaDestination.Tab(tab)))
    }

    fun goHomeToMap() {
        onRouteChanged()
        commitStack(listOf(AmmaDestination.Tab(MainTab.MAP)))
    }

    fun popBack(): Boolean {
        onRouteChanged()
        val current = _backStack.value
        if (current.size > 1) {
            commitStack(current.dropLast(1))
            return true
        }
        val root = current.firstOrNull()
        if (root is AmmaDestination.Tab && root.tab != MainTab.MAP) {
            commitStack(listOf(AmmaDestination.Tab(MainTab.MAP)))
            return true
        }
        return false
    }

    fun canHandleBack(): Boolean {
        val current = _backStack.value
        if (current.size > 1) return true
        val root = current.firstOrNull()
        return root is AmmaDestination.Tab && root.tab != MainTab.MAP
    }

    fun stepMissionBackward(current: AmmaDestination.Mission) {
        if (current.standaloneReview) {
            popBack()
            return
        }
        when (current.step) {
            MissionStep.EXPLORE -> popBack()
            MissionStep.LISTEN -> replaceTop(current.copy(step = MissionStep.EXPLORE))
            MissionStep.CLOZE -> replaceTop(current.copy(step = MissionStep.LISTEN))
            MissionStep.WRITE -> replaceTop(current.copy(step = MissionStep.CLOZE))
            MissionStep.SORT -> replaceTop(current.copy(step = MissionStep.WRITE))
            MissionStep.DRAW -> replaceTop(current.copy(step = MissionStep.SORT))
            MissionStep.QUIZ -> replaceTop(current.copy(step = MissionStep.DRAW))
        }
    }
}
