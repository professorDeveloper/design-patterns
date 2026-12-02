package dsatify.qbank

import dsatify.qbank.net.DsatifyApi
import dsatify.qbank.net.HttpClient

fun main() {
    println("── DSATify QBank Exporter ──")
    try {
        QbankExporter(DsatifyApi(HttpClient())).exportAll()
    } catch (e: Exception) {
        System.err.println("FATAL: ${e.message}")
        e.printStackTrace()
    }
}