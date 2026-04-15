package com.wayne.network.utils

import java.io.IOException

class NoConnectivityException : IOException() {
    override val message: String = "No internet connection"
}