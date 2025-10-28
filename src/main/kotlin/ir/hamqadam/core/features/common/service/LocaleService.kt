package ir.hamqadam.core.features.common.service

import ir.hamqadam.core.share.model.I18nString
import org.springframework.context.MessageSource
import org.springframework.stereotype.Service
import java.util.Locale

@Service
class LocaleService(
    private val messageSource: MessageSource
) {

    /**
     * [REFACTORED] Retrieves a message for all supported locales and constructs an I18nString object.
     * This version intelligently handles arguments of type I18nString.
     *
     * @param key The message key from the `.properties` files.
     * @param args Dynamic arguments. If an argument is an I18nString, the correct language variant will be used for each locale.
     * @return An [I18nString] object containing the translated and formatted messages.
     */
    fun getI18nMessage(key: String, vararg args: Any?): I18nString {

        // A helper function to extract the correct string for a given locale
        fun extractLocaleArg(arg: Any?, locale: Locale): Any? {
            return when (arg) {
                is I18nString -> when (locale.language) {
                    "en" -> arg.en
                    "fa" -> arg.fa
                    "ar" -> arg.ar
                    else -> arg.en // Default fallback
                }
                else -> arg
            }
        }

        val enArgs = args.map { extractLocaleArg(it, Locale.ENGLISH) }.toTypedArray()
        val faArgs = args.map { extractLocaleArg(it, Locale("fa")) }.toTypedArray()

        val messageEn = messageSource.getMessage(key, enArgs, "Message not found: $key", Locale.ENGLISH)
        val messageFa = messageSource.getMessage(key, faArgs, "کلید یافت نشد: $key", Locale("fa"))

        return I18nString(
            en = messageEn,
            fa = messageFa,
            ar = null
        )
    }
}