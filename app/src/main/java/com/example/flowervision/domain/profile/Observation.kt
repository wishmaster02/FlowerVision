package com.example.flowervision.domain.profile

import android.os.Parcel
import android.os.Parcelable

class Observation (
    val id: Long? = null,
    val flowerId: String? = null,
    val defaultPicture: String? = null,
    val commonName: String? = null,
    val scientificName: String? = null,
    val flowerGenus: String? = null,
    val flowerFamily: String? = null,
    val lat: Double? = null,
    val long: Double? = null,
    val location: String? = null,
    val date: String? = null
): Parcelable {

    constructor(parcel: Parcel) : this(
        parcel.readLong(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readDouble(),
        parcel.readDouble(),
        parcel.readString(),
        parcel.readString()
    )

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeLong(id ?: 0)
        dest.writeString(flowerId)
        dest.writeString(defaultPicture)
        dest.writeString(commonName)
        dest.writeString(scientificName)
        dest.writeString(flowerGenus)
        dest.writeString(flowerFamily)
        dest.writeDouble(lat ?: 0.0)
        dest.writeDouble(long ?: 0.0)
        dest.writeString(location)
        dest.writeString(date)
    }

    companion object CREATOR: Parcelable.Creator<Observation>{
        override fun createFromParcel(source: Parcel): Observation? {
            return Observation(source)
        }

        override fun newArray(size: Int): Array<out Observation?>? {
            return arrayOfNulls(size)
        }
    }
}