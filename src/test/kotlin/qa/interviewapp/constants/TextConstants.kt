package qa.interviewapp.constants

object TextConstants {
    // Main screen
    const val FIRST_ITEM = "Earth 1"
    const val LAST_ITEM = "Earth 11"
    const val DOWNLOAD_BUTTON = "DOWNLOAD"

    // Paywall
    const val PAYWALL_TITLE = "Premium"
    const val PAYWALL_MESSAGE = "Test paywall only. Billing is disabled; buttons show a short message and do not start a download."
    val PAYWALL_BUTTONS = listOf("SUBSCRIBE", "PURCHASE", "RESTORE PURCHASES", "NOT NOW")

    // Toasts after the paywall buttons
    const val SUBSCRIBE_TOAST = "Test paywall: subscribe (no-op)"
    const val PURCHASE_TOAST = "Test paywall: purchase (no-op)"
    const val RESTORE_TOAST = "Test paywall: restore (no-op)"
}
