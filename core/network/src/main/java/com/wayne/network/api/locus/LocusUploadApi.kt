package com.wayne.network.api.locus

import com.wayne.network.response.ApiResponse
import com.wayne.network.response.LocusData
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface LocusUploadApi {
    @FormUrlEncoded
    @POST(Endpoints.UPLOAD_LOCUS)
    suspend fun uploadLocus(@FieldMap fields: Map<String, String>): ApiResponse<LocusData>
}