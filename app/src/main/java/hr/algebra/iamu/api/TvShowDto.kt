package hr.algebra.iamu.api


data class TvShowDto(
    val id: Int,
    val name: String,
    val image: ImageDto?,
    val summary: String?,
    val genres: List<String>?,
    val rating: RatingDto?,
    val premiered: String?
) {
    data class ImageDto(val medium: String?, val original: String?)
    data class RatingDto(val average: Double?)
}
