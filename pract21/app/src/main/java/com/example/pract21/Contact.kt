package com.example.pract21

import com.google.gson.annotations.SerializedName

data class Contact(
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String
)