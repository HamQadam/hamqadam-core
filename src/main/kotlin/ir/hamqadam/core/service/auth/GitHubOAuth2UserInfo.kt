package com.cityscape.core.security.oauth2.user

import ir.hamqadam.core.service.auth.oauth2.user.OAuth2UserInfo
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.web.client.RestTemplate
import org.springframework.web.client.exchange
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import java.util.Locale
import java.util.Locale.getDefault

class GitHubOAuth2UserInfo(
    attributes: Map<String, Any>,
    private val accessToken: String
) : OAuth2UserInfo(attributes) {

    val logger: Logger = LoggerFactory.getLogger(GitHubOAuth2UserInfo::class.java)

    override fun getId(): String {
        return attributes["id"].toString()
    }

    override fun getName(): String? {
        return attributes["name"] as? String ?: attributes["login"] as? String
    }

    override fun getEmail(): String? {
        val email = attributes["email"] as? String
        if (!email.isNullOrBlank()) {
            return email
        }

        // --- اگر ایمیل در /user نبود، از /user/emails بگیر ---
        return fetchPrimaryEmailFromGithub()
    }

    override fun getImageUrl(): String? {
        return attributes["avatar_url"] as? String
    }

    private fun fetchPrimaryEmailFromGithub(): String? {
        val restTemplate = RestTemplate()

        val headers = HttpHeaders()
        headers.setBearerAuth(accessToken)

        val entity = HttpEntity<String>(headers)

        return try {
            val response = restTemplate.exchange<List<Map<String, Any>>>(
                "https://api.github.com/user/emails",
                HttpMethod.GET,
                entity
            )
            val emails = response.body ?: emptyList()

            logger.info("Fetched GitHub emails: ${emails}")

            (emails.firstOrNull { (it["primary"] as? Boolean) == true }?.get("email") as? String
                        ?: emails.firstOrNull()?.get("email") as? String
                        ?: attributes["email"] as? String
                        ?: "no-email@users.noreply.github.com").lowercase(getDefault())
        } catch (ex: Exception) {
            null
        }
    }
}
