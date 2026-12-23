package com.voxguard.app.telephony

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build

object DialerRoleManager {
    fun isDefaultDialer(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        return context.getSystemService(RoleManager::class.java)
            ?.isRoleHeld(RoleManager.ROLE_DIALER) == true
    }

    fun createRequestIntent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val manager = context.getSystemService(RoleManager::class.java) ?: return null
        return if (manager.isRoleAvailable(RoleManager.ROLE_DIALER))
            manager.createRequestRoleIntent(RoleManager.ROLE_DIALER) else null
    }
}
