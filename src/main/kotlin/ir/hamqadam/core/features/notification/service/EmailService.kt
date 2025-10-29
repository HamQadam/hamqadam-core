package ir.hamqadam.core.features.notification.service

import jakarta.mail.internet.MimeMessage
import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.MimeMessageHelper
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service

/**
 * A service dedicated to sending emails.
 */
@Service
class EmailService(
    private val mailSender: JavaMailSender,
    @Value("\${spring.mail.username}") private val fromEmail: String,
    @Value("\${hamqadam.url.frontend.base}") private val frontendBaseUrl: String,
    @Value("\${hamqadam.url.core.base}") private val coreBaseUrl: String,
) {
    /**
     * Sends a simple text email.
     * @param to The recipient's email address.
     * @param subject The subject of the email.
     * @param text The body of the email.
     */
    @Async
    fun sendSimpleMessage(
        to: String,
        subject: String,
        text: String,
    ) {
        val message = SimpleMailMessage()
        message.setFrom(fromEmail)
        message.setTo(to)
        message.setSubject(subject)
        message.setText(text)
//        mailSender.send(message)
    }

    /**
     * Sends a verification email to a new user.
     * @param to The recipient's email address.
     * @param token The verification token.
     */
    fun sendVerificationEmail(
        to: String,
        token: String,
    ) {
        // IMPORTANT: Use your actual backend URL here.
        val verificationUrl = "$coreBaseUrl/api/v1/auth/verify-email?token=$token"
        sendSimpleMessage(
            to,
            "Hamqadam Account Verification",
            "Welcome to Hamqadam! Please click the link below to verify your account:\n$verificationUrl",
        )
    }

    /**
     * Sends a password reset email to a user.
     * @param to The recipient's email address.
     * @param token The password reset token.
     */
    fun sendPasswordResetEmail(
        to: String,
        token: String,
    ) {
        val subject = "Hamqadam Password Reset"
        val resetUrl = "$frontendBaseUrl/reset-password?token=$token"
        val text =
            "You requested a password reset. Please click the link below to set a new password:\n$resetUrl\nIf you did not request this, please ignore this email."
        sendSimpleMessage(to, subject, text)
    }

    /**
     * Sends a journey invitation email to a prospective member.
     */
    fun sendJourneyInvitationEmail(
        toEmail: String,
        inviterName: String,
        journeyName: String,
        inviteLink: String,
    ) {
        val subject = "You're invited to join a journey: $journeyName"
        val body =
            """
            <html>
                <body>
                    <h2>Hello!</h2>
                    <p>Your friend, <strong>$inviterName</strong>, has invited you to join them on a journey called "<strong>$journeyName</strong>".</p>
                    <p>Click the button below to accept the invitation and start your journey.</p>
                    <a href="$inviteLink" 
                       style="background-color: #007bff; color: white; padding: 10px 20px; text-decoration: none; border-radius: 5px;">
                       Join the Journey
                    </a>
                    <p>$inviteLink</p>
                    <p>If you're not interested, you can simply ignore this email.</p>
                    <p>Best,<br/>The Team</p>
                </body>
            </html>
            """.trimIndent()

        // logic to send HTML email
        sendHtmlEmail(toEmail, subject, body)
    }

    @Async
    fun sendHtmlEmail(
        to: String,
        subject: String,
        htmlBody: String,
    ) {
        try {
            // 1. Create a MimeMessage
            val mimeMessage: MimeMessage = mailSender.createMimeMessage()

            // 2. Use the MimeMessageHelper to build the email
            // The 'true' flag in the constructor indicates a multipart message
            val helper = MimeMessageHelper(mimeMessage, true, "UTF-8")

            helper.setFrom(fromEmail)
            helper.setTo(to)
            helper.setSubject(subject)

            // 3. Set the email body as HTML
            // The 'true' flag here indicates that the text is HTML
            helper.setText(htmlBody, true)

            // 4. Send the email
            mailSender.send(mimeMessage)
        } catch (e: Exception) {
            // It's good practice to log any exceptions during email sending
            // logger.error("Failed to send HTML email to {}: {}", to, e.message)
            // You would need to inject a logger for this
            throw IllegalStateException("Failed to send email", e)
        }
    }
}
