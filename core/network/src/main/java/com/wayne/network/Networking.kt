package com.wayne.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.wayne.network.interceptor.LoggingInterceptor
import com.wayne.network.interceptor.NetworkInterceptor
import com.wayne.network.interceptor.TokenInterceptor
import okhttp3.Cache
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File

/** 連線建置*/
object Networking {

    fun <T> createService(baseUrl: String, client: OkHttpClient, service: Class<T>): T =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(
                MoshiConverterFactory.create(
                    Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
                )
            )
            .build()
            .create(service)

    // 無token的一般連線
    fun baseNormalClient(
        networkInterceptor: NetworkInterceptor,
        loggingInterceptor: LoggingInterceptor,
        cacheDir: File,
        cacheSize: Long
    ) = OkHttpClient.Builder().apply {
        cache(Cache(cacheDir, cacheSize))
        addInterceptor(networkInterceptor)
        addInterceptor(loggingInterceptor)
    }.build()

    // 帶token的連線
    fun baseAuthClient(
        networkInterceptor: NetworkInterceptor,
        tokenInterceptor: TokenInterceptor,
        loggingInterceptor: LoggingInterceptor,
        cacheDir: File,
        cacheSize: Long
    ) = OkHttpClient.Builder().apply {
        cache(Cache(cacheDir, cacheSize))
        addInterceptor(networkInterceptor)
        addInterceptor(tokenInterceptor)
        addInterceptor(loggingInterceptor)
    }.build()
}