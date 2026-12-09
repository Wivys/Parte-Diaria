package com.example.data

import android.content.Context
import android.content.SharedPreferences

data class TimeEntryDraft(
    val code: String = "",
    val description: String = "",
    val startTime: String = "",
    val endTime: String = ""
) {
    val isEmpty: Boolean
        get() = code.isEmpty() && description.isEmpty() && startTime.isEmpty() && endTime.isEmpty()
}

data class ProductionDraft(
    val sb: String = "",
    val kmInitialDigits: String = "",
    val kmFinalDigits: String = ""
)

data class FrontalDraft(
    val vmKmInitialDigits: String = "",
    val vmKmFinalDigits: String = "",
    val socariaKmInitialDigits: String = "",
    val socariaKmFinalDigits: String = "",
    val obs: String = ""
)

data class BoletimDrafts(
    val timeEntry: TimeEntryDraft = TimeEntryDraft(),
    val production: ProductionDraft = ProductionDraft(),
    val frontal: FrontalDraft = FrontalDraft()
)

class DraftStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): BoletimDrafts = BoletimDrafts(
        timeEntry = TimeEntryDraft(
            code = prefs.getString(KEY_TIME_CODE, "").orEmpty(),
            description = prefs.getString(KEY_TIME_DESC, "").orEmpty(),
            startTime = prefs.getString(KEY_TIME_START, "").orEmpty(),
            endTime = prefs.getString(KEY_TIME_END, "").orEmpty()
        ),
        production = ProductionDraft(
            sb = prefs.getString(KEY_PROD_SB, "").orEmpty(),
            kmInitialDigits = prefs.getString(KEY_PROD_KM_INI, "").orEmpty(),
            kmFinalDigits = prefs.getString(KEY_PROD_KM_FIN, "").orEmpty()
        ),
        frontal = FrontalDraft(
            vmKmInitialDigits = prefs.getString(KEY_FRONTAL_VM_INI, "").orEmpty(),
            vmKmFinalDigits = prefs.getString(KEY_FRONTAL_VM_FIN, "").orEmpty(),
            socariaKmInitialDigits = prefs.getString(KEY_FRONTAL_SOC_INI, "").orEmpty(),
            socariaKmFinalDigits = prefs.getString(KEY_FRONTAL_SOC_FIN, "").orEmpty(),
            obs = prefs.getString(KEY_FRONTAL_OBS, "").orEmpty()
        )
    )

    fun saveTimeEntryDraft(draft: TimeEntryDraft) {
        prefs.edit()
            .putString(KEY_TIME_CODE, draft.code)
            .putString(KEY_TIME_DESC, draft.description)
            .putString(KEY_TIME_START, draft.startTime)
            .putString(KEY_TIME_END, draft.endTime)
            .apply()
    }

    fun saveProductionDraft(draft: ProductionDraft) {
        prefs.edit()
            .putString(KEY_PROD_SB, draft.sb)
            .putString(KEY_PROD_KM_INI, draft.kmInitialDigits)
            .putString(KEY_PROD_KM_FIN, draft.kmFinalDigits)
            .apply()
    }

    fun saveFrontalDraft(draft: FrontalDraft) {
        prefs.edit()
            .putString(KEY_FRONTAL_VM_INI, draft.vmKmInitialDigits)
            .putString(KEY_FRONTAL_VM_FIN, draft.vmKmFinalDigits)
            .putString(KEY_FRONTAL_SOC_INI, draft.socariaKmInitialDigits)
            .putString(KEY_FRONTAL_SOC_FIN, draft.socariaKmFinalDigits)
            .putString(KEY_FRONTAL_OBS, draft.obs)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "boletim_field_drafts"
        private const val KEY_TIME_CODE = "time_code"
        private const val KEY_TIME_DESC = "time_desc"
        private const val KEY_TIME_START = "time_start"
        private const val KEY_TIME_END = "time_end"
        private const val KEY_PROD_SB = "prod_sb"
        private const val KEY_PROD_KM_INI = "prod_km_ini"
        private const val KEY_PROD_KM_FIN = "prod_km_fin"
        private const val KEY_FRONTAL_VM_INI = "frontal_vm_ini"
        private const val KEY_FRONTAL_VM_FIN = "frontal_vm_fin"
        private const val KEY_FRONTAL_SOC_INI = "frontal_soc_ini"
        private const val KEY_FRONTAL_SOC_FIN = "frontal_soc_fin"
        private const val KEY_FRONTAL_OBS = "frontal_obs"
    }
}
