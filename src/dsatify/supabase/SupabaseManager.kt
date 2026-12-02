package dsatify.supabase

object SupabaseManager {
    fun extractEverything() {
        val client = SupabaseClient()
        
        println("=== SUPABASE TO'LIQ EKSPORT ===")
        
        val tables = SupabaseDiscovery.getAvailableTables()
        
        SupabaseDiscovery.runDiscoveryReport(client)
        
        SupabaseTableExporter.exportAllTables(client, tables)
        
        SupabaseStorageExporter.exportAllBuckets(client)
        
        println("✅ Supabase'dan barcha ma'lumotlar 'output/supabase/' papkasiga yuklandi!")
    }
}