package com.contoh.autoklik

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import java.util.Calendar
import java.util.TimeZone

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 200, 48, 48)
        }
        fun field(label: String, value: String): EditText {
            box.addView(TextView(this).apply { text = label })
            return EditText(this).apply { setText(value); box.addView(this) }
        }
        fun button(label: String, action: () -> Unit) =
            box.addView(Button(this).apply { text = label; setOnClickListener { action() } })
        fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_LONG).show()

        val time = field("Jam mulai WIB (jam.menit.detik)", "00.00.00")
        val steps = field("Langkah: tulisan tombol|jeda_ms", "Konfirmasi|0\nBuat Pesanan|500")

        button("Aktifkan aksesibilitas") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        button("▶ Play") {
            val service = ClickService.instance ?: return@button toast("Aksesibilitas belum aktif")
            try {
                val (h, m, s) = time.text.toString().trim().split(".", ":").map { it.toInt() }
                val list = steps.text.toString().trim().lines().map {
                    val (label, d) = it.split("|").map(String::trim)
                    require(label.isNotEmpty())
                    Step(label, d.toLong())
                }
                val at = Calendar.getInstance(TimeZone.getTimeZone("Asia/Jakarta")).apply {
                    set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, m)
                    set(Calendar.SECOND, s); set(Calendar.MILLISECOND, 0)
                    // Jam sudah lewat hari ini: pakai jam yang sama besok
                    if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_MONTH, 1)
                }.timeInMillis
                service.schedule(at, list)
                toast("Menunggu ${time.text} WIB. Buka halaman yang dituju.")
            } catch (e: Exception) {
                toast("Format salah")
            }
        }
        button("Batal") { ClickService.instance?.stop() }
        setContentView(ScrollView(this).apply { addView(box) })
    }
}
