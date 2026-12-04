package com.example.myapplication.ui

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

internal val inrFormat: NumberFormat =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"))

private val smsDateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH)

internal fun formatMinor(minor: Long): String = inrFormat.format(minor / 100.0)

internal fun formatSigned(minor: Long): String =
    (if (minor >= 0) "+" else "-") + inrFormat.format(abs(minor) / 100.0)

internal fun formatDate(millis: Long): String = smsDateFormat.format(Date(millis))
