package ru.fabit.klyanchilka.rustore

import android.content.Context
import android.content.Intent
import androidx.annotation.StringRes
import androidx.core.net.toUri

fun openStore(context: Context, @StringRes urlFormat: Int, appId: String) {
    val url = context.getString(urlFormat, appId)
    val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}