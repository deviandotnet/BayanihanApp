package com.example.bayanihanapp.di

import com.example.bayanihanapp.BuildConfig
import android.content.Context
import android.content.SharedPreferences
import com.example.bayanihanapp.data.local.SessionManager
import com.example.bayanihanapp.data.repository.AuthRepositoryImpl
import com.example.bayanihanapp.data.repository.BasketRepositoryImpl
import com.example.bayanihanapp.data.repository.CategoryRepositoryImpl
import com.example.bayanihanapp.data.repository.FoodListingRepositoryImpl
import com.example.bayanihanapp.data.repository.TodoRepositoryImpl
import com.example.bayanihanapp.domain.repository.AuthRepository
import com.example.bayanihanapp.domain.repository.BasketRepository
import com.example.bayanihanapp.domain.repository.CategoryRepository
import com.example.bayanihanapp.domain.repository.FoodListingRepository
import com.example.bayanihanapp.domain.repository.TodoRepository
import com.example.bayanihanapp.data.repository.OrderRepositoryImpl
import com.example.bayanihanapp.domain.repository.OrderRepository
import com.example.bayanihanapp.presentation.home.HomeViewModel
import com.example.bayanihanapp.presentation.discover.DiscoverViewModel
import com.example.bayanihanapp.presentation.pantrymap.PantryMapViewModel
import com.example.bayanihanapp.presentation.login.LoginViewModel
import com.example.bayanihanapp.presentation.profile.ProfileViewModel
import com.example.bayanihanapp.presentation.register.RegisterViewModel
import com.example.bayanihanapp.presentation.todo.TodoListViewModel
import com.example.bayanihanapp.presentation.foodlistingdetail.FoodListingDetailViewModel
import com.example.bayanihanapp.presentation.basket.BasketViewModel
import com.example.bayanihanapp.presentation.orders.OrdersViewModel
import com.example.bayanihanapp.presentation.orderdetail.OrderDetailViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Core module — provides the singleton SupabaseClient instance.
 * Credentials are injected from BuildConfig (sourced from local.properties).
 */
val coreModule = module {
    single<SupabaseClient> {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_KEY
        ) {
            install(Postgrest)
        }
    }
}

/**
 * Data layer module — provides singleton repository implementations.
 * Each implementation is bound to its domain interface using
 * Koin's constructor-reference `singleOf` with `bind<Interface>()`.
 */
val dataModule = module {
    single<SharedPreferences> {
        get<Context>().getSharedPreferences("bayanihan_prefs", Context.MODE_PRIVATE)
    }
    single { SessionManager(get()) }
    singleOf(::AuthRepositoryImpl) { bind<AuthRepository>() }
    singleOf(::CategoryRepositoryImpl) { bind<CategoryRepository>() }
    singleOf(::FoodListingRepositoryImpl) { bind<FoodListingRepository>() }
    singleOf(::TodoRepositoryImpl) { bind<TodoRepository>() }
    singleOf(::BasketRepositoryImpl) { bind<BasketRepository>() }
    singleOf(::OrderRepositoryImpl) { bind<OrderRepository>() }
}

/**
 * Presentation layer module — provides ViewModel instances.
 * Koin scopes these to their lifecycle automatically via `viewModelOf`.
 */
val presentationModule = module {
    viewModelOf(::LoginViewModel)
    viewModelOf(::RegisterViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::TodoListViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::DiscoverViewModel)
    viewModelOf(::PantryMapViewModel)
    viewModelOf(::FoodListingDetailViewModel)
    viewModelOf(::BasketViewModel)
    viewModelOf(::OrdersViewModel)
    viewModelOf(::OrderDetailViewModel)
}
