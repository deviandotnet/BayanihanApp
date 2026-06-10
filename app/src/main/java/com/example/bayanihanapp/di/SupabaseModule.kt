package com.example.bayanihanapp.di

import com.example.bayanihanapp.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.annotations.SupabaseInternal
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

/**
 * Provides the singleton SupabaseClient instance.
 * Credentials are injected from BuildConfig (sourced from local.properties).
 */
object SupabaseModule {

    @OptIn(SupabaseInternal::class)
    val supabaseClient: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_KEY
        ) {
            install(Postgrest)
        }
    }
}
