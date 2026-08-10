package com.example.flowcontrol.network

import android.content.Context
import android.content.SharedPreferences

/**
 * Simple SharedPreferences-backed JWT token storage.
 */
class TokenManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("flowcontrol_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_EMP_ID = "emp_id"
        private const val KEY_EMP_NAME = "emp_name"
        private const val KEY_EMPLOYEE_ID = "employee_id"
    }

    fun saveToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun saveEmployeeInfo(id: Int, empId: String, name: String) {
        prefs.edit()
            .putInt(KEY_EMPLOYEE_ID, id)
            .putString(KEY_EMP_ID, empId)
            .putString(KEY_EMP_NAME, name)
            .apply()
    }

    fun getEmployeeId(): Int = prefs.getInt(KEY_EMPLOYEE_ID, -1)
    fun getEmpId(): String? = prefs.getString(KEY_EMP_ID, null)
    fun getEmpName(): String? = prefs.getString(KEY_EMP_NAME, null)

    fun clear() {
        prefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean = getToken() != null
}
