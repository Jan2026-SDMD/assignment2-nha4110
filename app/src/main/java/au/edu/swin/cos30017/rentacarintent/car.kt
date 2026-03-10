package au.edu.swin.cos30017.rentacarintent

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Car(
    val id: Int,
    val name: String,
    val model: String,
    val year: Int,
    val rating: Float,
    val km: Int,
    val costPerDay: Int,
    val images: List<Int>, // Changed from imageResId to images (List)
    var isFavorite: Boolean = false,
    var isRented: Boolean = false
) : Parcelable