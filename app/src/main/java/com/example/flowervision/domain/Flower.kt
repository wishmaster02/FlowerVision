package com.example.flowervision.domain

import android.os.Parcel
import android.os.Parcelable

data class Flower(
    val id: Int,
    val defaultPicture: String?,
    val commonName: String?,
    val scientificName: String?,
    val genus: String?,
    val family: String?
): Parcelable {

    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString()
    )

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeString(defaultPicture)
        dest.writeString(commonName)
        dest.writeString(scientificName)
        dest.writeString(genus)
        dest.writeString(family)
    }

    companion object CREATOR: Parcelable.Creator<Flower>{
        override fun createFromParcel(source: Parcel): Flower? {
            return Flower(source)
        }

        override fun newArray(size: Int): Array<out Flower?>? {
            return arrayOfNulls(size)
        }
    }
}