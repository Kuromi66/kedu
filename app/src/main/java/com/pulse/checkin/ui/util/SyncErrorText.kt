package com.pulse.checkin.ui.util

import com.pulse.checkin.data.cloud.SyncError
import com.pulse.checkin.ui.i18n.PulseStrings

fun SyncError.toUserMessage(strings: PulseStrings): String = when (this) {
    SyncError.INVALID_CREDENTIALS -> strings.loginFailed
    SyncError.EMAIL_TAKEN -> strings.emailRegistered
    SyncError.INVALID_INPUT -> strings.invalidInput
    SyncError.NETWORK -> strings.networkUnavailable
    SyncError.UNKNOWN -> strings.unknownError
}
