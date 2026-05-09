package com.example.flowervision.domain.profile

import android.os.Parcel
import android.os.Parcelable

data class Favorite(
    val flowerId: Int? = null,
    val defaultPicture: String? = null,
    val commonName: String? = null,
    val scientificName: String? = null,
    val flowerGenus: String? = null,
    val flowerFamily: String? = null,
    val timestamp: Int? = null
): Parcelable {

    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readInt()
    )

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(flowerId!!)
        dest.writeString(defaultPicture)
        dest.writeString(commonName)
        dest.writeString(scientificName)
        dest.writeString(flowerGenus)
        dest.writeString(flowerFamily)
        dest.writeInt(timestamp!!)
    }

    companion object CREATOR: Parcelable.Creator<Favorite>{
        override fun createFromParcel(source: Parcel): Favorite? {
            return Favorite(source)
        }

        override fun newArray(size: Int): Array<out Favorite?>? {
            return arrayOfNulls(size)
        }
    }
}