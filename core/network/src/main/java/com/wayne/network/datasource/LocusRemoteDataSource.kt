package com.wayne.network.datasource

import com.wayne.network.api.locus.LocusUploadApi
import com.wayne.network.request.UpLoadLocusRequest
import com.wayne.network.utils.toStringMap
import javax.inject.Inject

class LocusRemoteDataSource @Inject constructor(
    private val locusUploadApi: LocusUploadApi
) {
    suspend fun uploadLocus(request: UpLoadLocusRequest) =
        locusUploadApi.uploadLocus(request.toStringMap())
}