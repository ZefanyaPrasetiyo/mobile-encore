package com.example.mobile_encore.ui.components

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Helper untuk menampilkan Toast message
 *
 * Cara pakai:
 * val context = LocalContext.current
 * showToast(context, "Berhasil login")
 * showSuccessToast(context, "Order berhasil dibuat")
 * showErrorToast(context, "Gagal memuat data")
 */

// Toast biasa
fun showToast(context: android.content.Context, message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(context, message, duration).show()
}

// Toast untuk pesan sukses
fun showSuccessToast(context: android.content.Context, message: String) {
    Toast.makeText(context, "✓ $message", Toast.LENGTH_SHORT).show()
}

// Toast untuk pesan error
fun showErrorToast(context: android.content.Context, message: String) {
    Toast.makeText(context, "✗ $message", Toast.LENGTH_LONG).show()
}

// Toast panjang
fun showLongToast(context: android.content.Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
}
