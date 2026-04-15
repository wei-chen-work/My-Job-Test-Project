package com.wayne.network.response

import com.squareup.moshi.Json

data class AuthData (
    @Json(name = "id") //使用者流水號
    val userId: String? = null,
    @Json(name = "account") //使用者帳號
    val account: String? = null,
    @Json(name = "username") //使用者名稱
    val userName: String? = null,
    @Json(name = "email") //使用者信箱
    val email: String? = null,
    @Json(name = "group_id") //群組流水號
    val groupId: String? = null,
    @Json(name = "depName") //群組名稱
    val depName: String? = null,
    @Json(name = "depCategory") //群組類別（0：機關、1：廠商
    val depCategory: String? = null,
    @Json(name = "identity_id") //身分流水號
    val identityId: String? = null,
    @Json(name = "identityName") //身分名稱
    val identityName: String? = null,
    @Json(name = "jobTitle_id") //職稱流水號
    val jobTitleId: String? = null,
    @Json(name = "jobTitleName") //職稱名稱
    val jobTitleName: String? = null,
    @Json(name = "morse_change") //密碼是否超過90天（0：不須更改、1：需要更改）
    val morseChange: String? = null,
    @Json(name = "token") //金鑰
    val token: String? = null,
    @Json(name = "AppPurview") // APP登入權限
    val appPurview: String? = null,
)