package com.pingcheck.app

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

class MainActivity : AppCompatActivity() {
    private var job: Job? = null
    private val results = ArrayList<Long?>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val host = findViewById<EditText>(R.id.hostInput)
        val btn = findViewById<Button>(R.id.startBtn)
        findViewById<Button>(R.id.presetGoogle).setOnClickListener { host.setText("8.8.8.8") }
        findViewById<Button>(R.id.presetCloudflare).setOnClickListener { host.setText("1.1.1.1") }
        findViewById<Button>(R.id.presetGame).setOnClickListener { host.setText("dynamodb.ap-southeast-1.amazonaws.com") }
        findViewById<Button>(R.id.presetFreeFire).setOnClickListener { host.setText("ff.garena.com") }

        btn.setOnClickListener {
            if (job?.isActive == true) { job?.cancel(); btn.text = "Start"; return@setOnClickListener }
            results.clear(); findViewById<PingGraphView>(R.id.graph).clear()
            btn.text = "Stop"
            val target = host.text.toString().trim()
            job = lifecycleScope.launch {
                while (isActive) {
                    val ms = withContext(Dispatchers.IO) { Pinger.ping(target) }
                    show(ms)
                    delay(1000)
                }
            }
        }
    }

    private fun show(ms: Long?) {
        results.add(ms)
        findViewById<PingGraphView>(R.id.graph).add(ms)
        val cur = findViewById<TextView>(R.id.currentPing)
        val q = findViewById<TextView>(R.id.quality)
        if (ms == null) {
            cur.text = "লস"; cur.setTextColor(Color.parseColor("#FF4D4D")); q.text = "প্যাকেট হারিয়েছে"
        } else {
            cur.text = "$ms ms"
            val (label, color) = when {
                ms < 50 -> "চমৎকার — গেমের জন্য দারুণ" to "#3DDC84"
                ms < 100 -> "ভালো" to "#A8E05F"
                ms < 200 -> "মোটামুটি — একটু ল্যাগ হতে পারে" to "#FFC107"
                else -> "খারাপ — অনেক ল্যাগ" to "#FF4D4D"
            }
            cur.setTextColor(Color.parseColor(color)); q.text = label
        }
        val ok = results.filterNotNull()
        val jitter = if (ok.size > 1) ok.zipWithNext { a, b -> abs(a - b) }.average().toLong() else 0
        val loss = (results.count { it == null } * 100) / results.size
        findViewById<TextView>(R.id.stats).text =
            if (ok.isEmpty()) "গড়: --\nসর্বনিম্ন: --\nসর্বোচ্চ: --\nজিটার: --\nপ্যাকেট লস: $loss%"
            else "গড়: ${ok.average().toLong()} ms\nসর্বনিম্ন: ${ok.min()} ms\nসর্বোচ্চ: ${ok.max()} ms\nজিটার: $jitter ms\nপ্যাকেট লস: $loss%"
    }
}
