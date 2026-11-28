package qa.interviewapp.screens

import qa.interviewapp.screens.main.MainScreen
import qa.interviewapp.screens.paywall.PaywallDialog
import qa.interviewapp.screens.shared.Toast
import qa.interviewapp.screens.splash.SplashScreen

/**
 * The single entry point to screens. Android only today; an iOS implementation
 * would be chosen here by platform, and the tests would not change.
 */
object Screens {
    val splash = SplashScreen()
    val main = MainScreen()
    val paywall = PaywallDialog()
    val toast = Toast()
}
