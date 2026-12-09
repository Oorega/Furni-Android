package com.example.furni.ui.home

import android.content.Context
import android.widget.Toast

fun openFurniCare(context: Context) {
    val intent = context.packageManager
        .getLaunchIntentForPackage("com.example.furni_care")
    if (intent != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(
            context,
            "Furni Care is not installed on this device",
            Toast.LENGTH_LONG
        ).show()
    }
}