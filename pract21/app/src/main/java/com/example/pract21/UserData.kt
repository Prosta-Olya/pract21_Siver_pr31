package com.example.pract21

import com.google.gson.annotations.SerializedName

data class UserData(
    @SerializedName("password") val password: String,
    @SerializedName("contacts") val contacts: MutableList<Contact> = mutableListOf()
)
