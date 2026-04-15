package com.wayne.network

import java.util.Properties

interface ConfigProvider {
    fun getUrl(): String
    fun getNlscUrl(): String
}

/** 連線網址選擇 */
class Config(private val isDebug: Boolean) : ConfigProvider {
    private val config: Properties = loadConfig()

    override fun getUrl(): String = if (isDebug) config.getProperty("debug_url_out") else config.getProperty("formal_url")

    override fun getNlscUrl(): String = config.getProperty("nlsc_url")

    private fun loadConfig(): Properties {
        val properties = Properties()
        val inputStream = javaClass.classLoader?.getResourceAsStream("config.properties")
        inputStream?.use { properties.load(it) }
        return properties
    }
}