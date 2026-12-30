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
            setPadding(48, 120, 48, 48)
        }
        fun field(label: String, value: String): EditText {
            box.addView(TextView(this).apply { text = label })
            return EditText(this).apply { setText(value); box.addView(this) }
        }
        fun button(label: String, action: () -> Unit) =
            box.addView(Button(this).apply { text = label; setOnClickListener { action() } })
        fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_LONG).show()

        val time = field("Jam mulai WIB (jam:menit:detik)", "18:00:00")
        val steps = field("Langkah: x,y,jeda_ms (satu baris satu tap)", "360,1450,0\n550,1450,500")

        button("Aktifkan aksesibilitas") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        button("▶ Play") {
            val service = ClickService.instance ?: return@button toast("Aksesibilitas belum aktif")
            try {
                val (h, m, s) = time.text.toString().trim().split(":").map { it.toInt() }
                val list = steps.text.toString().trim().lines().map {
                    val (x, y, d) = it.split(",").map(String::trim)
                    Step(x.toFloat(), y.toFloat(), d.toLong())
                }
                val at = Calendar.getInstance(TimeZone.getTimeZone("Asia/Jakarta")).apply {
                    set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, m)
                    set(Calendar.SECOND, s); set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                if (at < System.currentTimeMillis()) return@button toast("Jam sudah lewat")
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
