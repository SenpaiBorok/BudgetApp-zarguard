data class CategorySummary(
    val name: String,
    val limit: Double,
    val totalSpent: Double
) {
    val remaining: Double
        get() = limit - totalSpent
}
