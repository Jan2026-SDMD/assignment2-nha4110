package au.edu.swin.cos30017.rentacarintent

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Car(
    val id: Int,
    val name: String,
    val model: String,
    val year: Int,
    var rating: Float,
    val costPerDay: Int,
    var isFavorite: Boolean = false,
    var isRented: Boolean = false,
    val imageResId: Int
) : Parcelable