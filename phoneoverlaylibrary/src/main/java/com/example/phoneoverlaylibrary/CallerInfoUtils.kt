package com.example.phoneoverlaylibrary

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.InputStreamReader

object CallerInfoUtils {

    private const val TAG = "CallerInfoUtils"
    private var callerInfoList: List<CallerInfo>? = null

    fun loadCallerInfo(context: Context) {
        val inputStream = context.resources.openRawResource(R.raw.caller_info)
        val reader = InputStreamReader(inputStream)
        val type = object : TypeToken<List<CallerInfo>>() {}.type
        callerInfoList = Gson().fromJson(reader, type)
        reader.close()
        Log.d(TAG, "Loaded caller info: $callerInfoList")
    }

    fun getCallerInfo(context: Context, phoneNumber: String?): CallerInfo? {
        if (callerInfoList == null) {
            loadCallerInfo(context)
        }
        val callerInfo = callerInfoList?.find { it.phoneNumber == phoneNumber }
        Log.d(TAG, "Searching for phone number: $phoneNumber, found: $callerInfo")
        return callerInfo
    }
}
