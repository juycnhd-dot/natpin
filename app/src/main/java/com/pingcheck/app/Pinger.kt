package com.pingcheck.app

import java.net.InetSocketAddress
import java.net.Socket

object Pinger {
    fun ping(host: String): Long? = icmp(host) ?: tcp(host)

    private fun icmp(host: String): Long? = try {
        val p = ProcessBuilder("ping", "-c", "1", "-W", "2", host).redirectErrorStream(true).start()
        val out = p.inputStream.bufferedReader().readText()
        p.waitFor()
        Regex("time[=<]([0-9.]+)").find(out)?.groupValues?.get(1)?.toDouble()?.toLong()
    } catch (e: Exception) { null }

    private fun tcp(host: String): Long? = try {
        val start = System.nanoTime()
        Socket().use { it.connect(InetSocketAddress(host, 443), 2000) }
        (System.nanoTime() - start) / 1_000_000
    } catch (e: Exception) { null }
}
