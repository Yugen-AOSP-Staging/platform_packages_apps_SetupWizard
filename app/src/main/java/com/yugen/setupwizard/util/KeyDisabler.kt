/*
 * SPDX-FileCopyrightText: 2026 YugenProject
 * SPDX-License-Identifier: Apache-2.0
 */

package com.yugen.setupwizard.util

import android.os.Parcel
import android.os.ServiceManager
import android.util.Log

/**
 * Minimal client for the vendor.lineage.touch.IKeyDisabler AIDL service without
 * depending on the Lineage SDK at build time.
 */
object KeyDisabler {
    private const val TAG = "KeyDisabler"
    private const val SERVICE_NAME = "vendor.lineage.touch.IKeyDisabler/default"
    private const val DESCRIPTOR = "vendor.lineage.touch.IKeyDisabler"
    private const val TRANSACTION_SET_ENABLED = 2

    @JvmStatic
    fun isSupported(): Boolean = ServiceManager.waitForDeclaredService(SERVICE_NAME) != null

    @JvmStatic
    fun setEnabled(enabled: Boolean): Boolean {
        val service = ServiceManager.waitForDeclaredService(SERVICE_NAME) ?: return false
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        return try {
            data.writeInterfaceToken(DESCRIPTOR)
            data.writeInt(if (enabled) 1 else 0)
            service.transact(TRANSACTION_SET_ENABLED, data, reply, 0)
            reply.readException()
            true
        } catch (e: Exception) {
            Log.w(TAG, "Failed to update key disabler state", e)
            false
        } finally {
            data.recycle()
            reply.recycle()
        }
    }
}
