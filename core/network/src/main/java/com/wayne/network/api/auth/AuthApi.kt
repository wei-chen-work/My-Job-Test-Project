package com.wayne.network.api.auth

import com.wayne.network.response.ApiResponse
import com.wayne.network.response.AuthData
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface AuthApi {
    @FormUrlEncoded
    @POST(Endpoints.AUTH_LOGIN)
    suspend fun basicLogin(@FieldMap fields: Map<String, String>): ApiResponse<AuthData>
}