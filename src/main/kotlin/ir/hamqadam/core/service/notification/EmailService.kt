package ir.hamqadam.core.service.notification

import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Service

/**
 * A service dedicated to sending emails.
 */
@Service
class EmailService(
    private val mailSender: JavaMailSender,
    @Value("\${spring.mail.username}") private val fromEmail: String,
) {
    /**
     * Sends a simple text email.
     * @param to The recipient's email address.
     * @param subject The subject of the email.
     * @param text The body of the email.
     */
    fun sendSimpleMessage(to: String, subject: String, text: String) {
        val message = SimpleMailMessage()
        message.setFrom(fromEmail)
        message.setTo(to)
        message.setSubject(subject)
        message.setText(text)
        mailSender.send(message)
    }

    /**
     * Sends a verification email to a new user.
     * @param to The recipient's email address.
     * @param token The verification token.
     */
    fun sendVerificationEmail(to: String, token: String) {
        val subject = "Hamqadam Account Verification"
        // IMPORTANT: Use your actual backend URL here.
        val verificationUrl = "http://localhost:8080/api/v1/auth/verify-email?token=$token"
        val text = "Welcome to Hamqadam! Please click the link below to verify your account:\n$verificationUrl"
        sendSimpleMessage(to, subject, text)
    }
}