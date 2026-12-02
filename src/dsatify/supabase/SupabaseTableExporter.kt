package dsatify.supabase

import dsatify.qbank.io.JsonStore
import java.io.File

object SupabaseTableExporter {
    fun exportAllTables(client: SupabaseClient, tables: List<String>) {
        val dbDir = File("output/supabase/db").apply { mkdirs() }
        println("→ Jadvallar to'liq yuklanmoqda...")

        for (table in tables) {
            val file = File(dbDir, "$table.json")
            if (file.exists() && file.length() > 10) {
                println("  [skip] $table.json (allaqachon mavjud)")
                continue
            }

            try {
                println("  ↓ $table yuklanmoqda...")
                val allData = client.fetchAllRows(table)
                JsonStore.writeElement(file, allData)
                println("    ✅ $table: ${allData.size} qator saqlandi.")
            } catch (e: Exception) {
                println("    ❌ $table yuklanmadi: RLS yoki xato (${e.message?.take(50)})")
            }
        }
    }
}