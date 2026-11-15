package com.example.algchymns.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object AlgcApiClient {
    private const val BASE_URL = "https://algc-api-production-0f6d.up.railway.app"

    // JSON parser with Kotlin support, apparently, JS has this in-built, so i didn't have to do it.
    private val moshi = Moshi
        .Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    // allows to log requests and responses in `Logcat`
    private val okHttpClient = OkHttpClient
        .Builder()
        .addInterceptor(
            HttpLoggingInterceptor()
                .apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }
        )
        .build()

    val retrofit: Retrofit = Retrofit
        .Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(
            MoshiConverterFactory
                .create(moshi)
        )
        .build()

    val algcApi: AlgcApiService = retrofit.create(
        AlgcApiService::class.java
    )
}