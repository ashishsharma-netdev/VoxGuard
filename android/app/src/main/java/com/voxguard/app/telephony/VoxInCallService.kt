package com.voxguard.app.telephony

import android.telecom.Call
import android.telecom.InCallService
import android.util.Log

/** Android binds this service when the user grants VoxGuard the default dialer role. */
class VoxInCallService : InCallService() {
    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        Log.i("VoxGuard", "Call added; state=${call.state}")
        // Call UI and user-controlled actions are implemented in the telephony milestone.
        // No automatic answer or covert recording is performed.
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        Log.i("VoxGuard", "Call removed")
    }
}
