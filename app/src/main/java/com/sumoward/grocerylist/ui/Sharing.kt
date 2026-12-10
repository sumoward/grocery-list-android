package com.sumoward.grocerylist.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

fun shareToWhatsApp(context: Context, text: String) {
    val base = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    val whatsApp = listOf("com.whatsapp", "com.whatsapp.w4b").firstOrNull { pkg ->
        Intent(base).setPackage(pkg).resolveActivity(context.packageManager) != null
    }
    try {
        if (whatsApp != null) {
            context.startActivity(Intent(base).setPackage(whatsApp))
        } else {
            context.startActivity(Intent.createChooser(base, "Share grocery list"))
        }
    } catch (_: ActivityNotFoundException) {
        context.startActivity(Intent.createChooser(base, "Share grocery list"))
    }
}

fun shareAnywhere(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(intent, "Share grocery list"))
}

fun openUrl(context: Context, url: String) {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}
