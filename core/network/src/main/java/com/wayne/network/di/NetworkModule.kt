package com.wayne.network.di

import android.content.Context
import android.content.pm.ApplicationInfo
import com.wayne.network.Config
import com.wayne.network.ConfigProvider
import com.wayne.network.Networking
import com.wayne.network.api.auth.AuthApi
import com.wayne.network.api.locus.LocusUploadApi
import com.wayne.network.interceptor.LoggingInterceptor
import com.wayne.network.interceptor.NetworkInterceptor
import com.wayne.network.interceptor.TokenInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/** 連線模組 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val CACHE_SIZE = 50L * 1024 * 1024 //50MB
    private const val CONNECT_TIMEOUT = 10L
    private const val READ_TIMEOUT = 20L
    private const val WRITE_TIMEOUT = 20L
    private const val CALL_TIMEOUT = 30L
    private const val UPLOAD_READ_TIMEOUT = 2L
    private const val UPLOAD_WRITE_TIMEOUT = 30L

    @Provides
    @NormalClient
    @Singleton
    fun provideNormalClient(
        @ApplicationContext context: Context,
        networkInterceptor: NetworkInterceptor,
        loggingInterceptor: LoggingInterceptor,
    ): OkHttpClient = Networking.baseNormalClient(
        networkInterceptor, loggingInterceptor, context.cacheDir, CACHE_SIZE
    ).newBuilder()
        .connectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
        .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
        .writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)
        .callTimeout(CALL_TIMEOUT, TimeUnit.SECONDS)
        .build()

    @Provides
    @AuthClient
    @Singleton
    fun provideAuthClient(
        @ApplicationContext context: Context,
        networkInterceptor: NetworkInterceptor,
        tokenInterceptor: TokenInterceptor,
        loggingInterceptor: LoggingInterceptor,
    ): OkHttpClient = Networking.baseAuthClient(
        networkInterceptor, tokenInterceptor, loggingInterceptor, context.cacheDir, CACHE_SIZE
    ).newBuilder()
        .connectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
        .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
        .writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)
        .callTimeout(CALL_TIMEOUT, TimeUnit.SECONDS)
        .build()

    // 檔案傳輸用
    @Provides
    @UploadClient
    @Singleton
    fun provideUploadClient(
        @AuthClient authClient: OkHttpClient
    ): OkHttpClient = authClient.newBuilder()
        .writeTimeout(UPLOAD_WRITE_TIMEOUT , TimeUnit.SECONDS)
        .readTimeout(UPLOAD_READ_TIMEOUT , TimeUnit.MINUTES)
        .build()

    @Provides
    @Singleton
    fun provideLoginApi(
        @BaseUrl baseUrl: String,
        @NormalClient okHttpClient: OkHttpClient
    ): AuthApi = Networking.createService(
        baseUrl,
        okHttpClient,
        AuthApi::class.java
    )

    @Provides
    @Singleton
    fun provideWorkUploadApi(
        @BaseUrl baseUrl: String,
        @UploadClient okHttpClient: OkHttpClient
    ): LocusUploadApi = Networking.createService(
        baseUrl,
        okHttpClient,
        LocusUploadApi::class.java
    )

    @Provides
    @Singleton
    fun provideConfigProvider(
        @ApplicationContext context: Context
    ): ConfigProvider {
        // 用 ApplicationInfo 判斷 debug
        val isDebug = (context.applicationInfo.flags and
                ApplicationInfo.FLAG_DEBUGGABLE) != 0
        return Config(isDebug)
    }

    @Provides
    @Singleton
    @BaseUrl
    fun provideBaseUrl(config: ConfigProvider): String = config.getUrl()
}