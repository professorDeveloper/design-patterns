package dsatify.qbank.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Domain(
    val id: String = "",
    @SerialName("test_id") val testId: String? = null,
    val name: String = "",
    val description: String? = null,
    @SerialName("is_active") val isActive: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class Skill(
    val id: String = "",
    @SerialName("domain_id") val domainId: String = "",
    val name: String = "",
    val description: String? = null,
    @SerialName("is_active") val isActive: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("is_free") val isFree: Boolean = false
)

@Serializable
data class Source(
    val id: String = "",
    val name: String = "",
    val slug: String = "",
    @SerialName("is_default") val isDefault: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class Taxonomy(
    val domains: List<Domain> = emptyList(),
    val skills: List<Skill> = emptyList(),
    val sources: List<Source> = emptyList()
)