package com.otg.bingo

import com.otg.bingo.nav.AppNavigator
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

object IosApp : KoinComponent {
    val navigator: AppNavigator by inject()
}
