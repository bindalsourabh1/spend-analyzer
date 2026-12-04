package com.example.myapplication.data.sms

import android.content.Context
import android.provider.Telephony

object SmsReader {

    data class RawSms(
        val id: Long,
        val address: String,
        val body: String,
        val timestampMillis: Long
    )

    fun readInbox(context: Context): List<RawSms> {
        val result = mutableListOf<RawSms>()
        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE
        )
        context.contentResolver.query(
            Telephony.Sms.Inbox.CONTENT_URI,
            projection,
            null,
            null,
            "${Telephony.Sms.DATE} DESC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(Telephony.Sms._ID)
            val addrCol = cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
            val bodyCol = cursor.getColumnIndexOrThrow(Telephony.Sms.BODY)
            val dateCol = cursor.getColumnIndexOrThrow(Telephony.Sms.DATE)
            while (cursor.moveToNext()) {
                result += RawSms(
                    id = cursor.getLong(idCol),
                    address = cursor.getString(addrCol) ?: "",
                    body = cursor.getString(bodyCol) ?: "",
                    timestampMillis = cursor.getLong(dateCol)
                )
            }
        }
        return result
    }
}
