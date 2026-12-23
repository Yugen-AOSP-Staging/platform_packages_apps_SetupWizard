/*
 * SPDX-FileCopyrightText: 2026 YugenProject
 * SPDX-License-Identifier: Apache-2.0
 */

package com.yugen.setupwizard.settings

import android.os.Bundle
import android.os.UserHandle
import android.provider.Settings
import android.view.View
import com.google.android.material.button.MaterialButtonToggleGroup
import com.yugen.setupwizard.R
import com.yugen.setupwizard.base.BaseSetupWizardActivity
import com.yugen.setupwizard.util.updateCheckedIcons

class PanelSettingsActivity : BaseSetupWizardActivity() {

    private var isDualShade = true
    private var useModularPanel = true
    private lateinit var styleGroup: MaterialButtonToggleGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setDescriptionText(getString(R.string.panels_summary))

        val panelGroup = findViewById<MaterialButtonToggleGroup>(R.id.panel_mode_group)
        styleGroup = findViewById(R.id.panel_style_group)

        isDualShade =
            Settings.Secure.getIntForUser(
                contentResolver,
                SETTING_DUAL_SHADE,
                1,
                UserHandle.USER_CURRENT,
            ) != 0
        useModularPanel =
            Settings.Secure.getIntForUser(
                contentResolver,
                SETTING_QS_STYLE,
                STYLE_MODULAR,
                UserHandle.USER_CURRENT,
            ) == STYLE_MODULAR

        panelGroup.check(if (isDualShade) R.id.mode_separate else R.id.mode_combined)
        styleGroup.check(if (useModularPanel) R.id.style_modular else R.id.style_aosp)

        panelGroup.addOnButtonCheckedListener { _, checkedId, checked ->
            if (!checked) return@addOnButtonCheckedListener
            isDualShade = checkedId == R.id.mode_separate
            if (!isDualShade) {
                // Modular Quick Settings requires separate panels.
                useModularPanel = false
                styleGroup.check(R.id.style_aosp)
            }
            updateStyleAvailability()
            panelGroup.updateCheckedIcons(R.drawable.ic_check)
            styleGroup.updateCheckedIcons(R.drawable.ic_check)
        }

        styleGroup.addOnButtonCheckedListener { _, checkedId, checked ->
            if (!checked) return@addOnButtonCheckedListener
            useModularPanel = checkedId == R.id.style_modular
            if (useModularPanel && !isDualShade) {
                isDualShade = true
                panelGroup.check(R.id.mode_separate)
            }
            panelGroup.updateCheckedIcons(R.drawable.ic_check)
            styleGroup.updateCheckedIcons(R.drawable.ic_check)
        }

        panelGroup.updateCheckedIcons(R.drawable.ic_check)
        styleGroup.updateCheckedIcons(R.drawable.ic_check)
        updateStyleAvailability()
    }

    private fun updateStyleAvailability() {
        styleGroup.isEnabled = isDualShade
        for (i in 0 until styleGroup.childCount) {
            styleGroup.getChildAt(i).isEnabled = isDualShade
            styleGroup.getChildAt(i).alpha = if (isDualShade) 1f else 0.5f
        }
    }

    override fun onNextPressed() {
        Settings.Secure.putIntForUser(
            contentResolver,
            SETTING_DUAL_SHADE,
            if (isDualShade) 1 else 0,
            UserHandle.USER_CURRENT,
        )
        Settings.Secure.putIntForUser(
            contentResolver,
            SETTING_QS_STYLE,
            if (isDualShade && useModularPanel) STYLE_MODULAR else STYLE_AOSP,
            UserHandle.USER_CURRENT,
        )
        super.onNextPressed()
    }

    override val layoutResId = R.layout.setup_panels

    override val titleResId = R.string.setup_panels

    override val iconResId = R.drawable.ic_panels

    companion object {
        private const val SETTING_DUAL_SHADE = "dual_shade"
        private const val SETTING_QS_STYLE = "ax_qs_style"
        private const val STYLE_AOSP = 0
        private const val STYLE_MODULAR = 1
    }
}
