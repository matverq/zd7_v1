package com.example.zd7_v1_politov.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index
import com.google.gson.annotations.SerializedName

@Entity(tableName = "tours")
data class Tour(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val countryName: String,
    val title: String,
    val price: Double,
    val imageUrl: String = ""
)

@Entity(tableName = "clients")
data class Client(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val discount: Int = 0
)

@Entity(
    tableName = "orders",
    foreignKeys = [
        ForeignKey(entity = Client::class, parentColumns = ["id"], childColumns = ["clientId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Tour::class, parentColumns = ["id"], childColumns = ["tourId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index(value = ["clientId"]), Index(value = ["tourId"])]
)
data class Order(
    @PrimaryKey(autoGenerate = true) val orderNumber: Int = 0,
    val clientId: Int,
    val tourId: Int
)

data class Country(
    @SerializedName("name") val name: CountryName?,
    @SerializedName("flags") val flags: CountryFlags?
)

data class CountryName(@SerializedName("common") val common: String?)
data class CountryFlags(@SerializedName("png") val png: String?)