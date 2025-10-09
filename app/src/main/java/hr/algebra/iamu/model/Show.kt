package hr.algebra.iamu.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Show(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val summary: String?,
    val genres: List<String> = emptyList(),
    val rating: Double? = null,
    val premiered: String? = null
) : Parcelable