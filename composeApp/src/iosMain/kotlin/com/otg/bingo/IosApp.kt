package com.otg.bingo

import com.otg.bingo.nav.SessionNavigator
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

object IosApp : KoinComponent {
    val sessionNavigator: SessionNavigator by inject()
}
