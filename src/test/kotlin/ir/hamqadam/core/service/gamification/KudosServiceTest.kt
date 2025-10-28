package ir.hamqadam.core.service.gamification

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.features.common.service.LocaleService
import ir.hamqadam.core.features.gamification.dto.KudosCreationRequest
import ir.hamqadam.core.features.gamification.model.Kudos
import ir.hamqadam.core.features.gamification.repository.KudosRepository
import ir.hamqadam.core.features.gamification.service.KudosService
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.notification.service.NotificationManager
import ir.hamqadam.core.share.service.PolymorphicTargetValidator
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.util.*

@ExtendWith(MockitoExtension::class)
class KudosServiceTest {

    @Mock private lateinit var kudosRepository: KudosRepository
    @Mock private lateinit var userRepository: UserRepository
    @Mock private lateinit var notificationManager: NotificationManager
    @Mock private lateinit var validator: PolymorphicTargetValidator
    @Mock private lateinit var localeService: LocaleService

    @InjectMocks
    private lateinit var kudosService: KudosService

    @Test
    fun `giveKudos should succeed and notify receiver`() {
        // ARRANGE
        val giver = User(id = UUID.randomUUID(), email = "giver@example.com", fullName = mock())
        val receiver = User(id = UUID.randomUUID(), email = "receiver@example.com", fullName = mock())
        val request = KudosCreationRequest(
            receiverId = receiver.id,
            message = "Great job!",
            parentEntityId = null,
            parentEntityType = null
        )

        whenever(userRepository.findById(receiver.id)).thenReturn(Optional.of(receiver))
        whenever(kudosRepository.save(any<Kudos>())).thenAnswer { it.arguments[0] }
        whenever(localeService.getI18nMessage(any(), any())).thenReturn(mock())

        // ACT
        val result = kudosService.giveKudos(request, giver)

        // ASSERT
        assertNotNull(result)
        assertEquals(giver.id, result.giver.id)
        assertEquals(receiver.id, result.receiver.id)

        // Verify notification was sent to the correct receiver
        verify(notificationManager, times(1)).notifyUser(eq(receiver), any(), any())
    }

    @Test
    fun `giveKudos should throw BadRequestException when giver and receiver are the same`() {
        // ARRANGE
        val giver = User(id = UUID.randomUUID(), email = "giver@example.com", fullName = mock())
        val request = KudosCreationRequest(
            receiverId = giver.id, // Giver is the same as receiver
            message = "To myself",
            parentEntityId = null,
            parentEntityType = null
        )

        // ACT & ASSERT
        val exception = assertThrows<BadRequestException> {
            kudosService.giveKudos(request, giver)
        }

        assertEquals("kudos.give.self", exception.message)
        verify(kudosRepository, never()).save(any())
    }
}