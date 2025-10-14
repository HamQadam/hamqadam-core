package ir.hamqadam.core.features.auth.service.user

import ir.hamqadam.core.features.auth.service.GitHubOAuth2UserInfo
import ir.hamqadam.core.exception.OAuth2AuthenticationProcessingException

object OAuth2UserInfoFactory {
    fun getOAuth2UserInfo(registrationId: String, attributes: Map<String, Any>, accessToken: String?): OAuth2UserInfo {
        return when (registrationId.lowercase()) {
            "google" -> GoogleOAuth2UserInfo(attributes)
            "github" -> GitHubOAuth2UserInfo(attributes, accessToken ?: "")
            "linkedin" -> LinkedinOAuth2UserInfo(attributes)
            else -> throw OAuth2AuthenticationProcessingException("Sorry! Login with $registrationId is not supported yet.")
        }
    }
}

abstract class OAuth2UserInfo(protected val attributes: Map<String, Any>) {
    abstract fun getId(): String
    abstract fun getName(): String?
    abstract fun getEmail(): String?
    abstract fun getImageUrl(): String?
}

class GoogleOAuth2UserInfo(attributes: Map<String, Any>) : OAuth2UserInfo(attributes) {
    override fun getId(): String = attributes["sub"] as String
    override fun getName(): String = attributes["name"] as String
    override fun getEmail(): String = attributes["email"] as String
    override fun getImageUrl(): String? = attributes["picture"] as? String
}

//class GithubOAuth2UserInfo(attributes: Map<String, Any>) : OAuth2UserInfo(attributes) {
//    override fun getId(): String = (attributes["id"]).toString()
//    override fun getName(): String = attributes["name"] as? String ?: attributes["login"] as String
//    override fun getEmail(): String = attributes["email"] as? String ?: "" // GitHub email can be null
//    override fun getImageUrl(): String? = attributes["avatar_url"] as? String
//}

class LinkedinOAuth2UserInfo(attributes: Map<String, Any>) : OAuth2UserInfo(attributes) {
    override fun getId(): String = attributes["id"] as String
    // Note: LinkedIn API for name and picture might require specific permissions and parsing
    override fun getName(): String = "${attributes["localizedFirstName"]} ${attributes["localizedLastName"]}"
    override fun getEmail(): String = "" // Email is fetched from a separate endpoint for LinkedIn
    override fun getImageUrl(): String? = null // Picture is fetched from a separate endpoint
}
