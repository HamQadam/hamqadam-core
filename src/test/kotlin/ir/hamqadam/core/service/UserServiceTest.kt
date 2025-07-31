//package ir.hamqadam.core.service
//
//import ir.hamqadam.core.controller.dto.auth.UserRegistrationRequest
//import ir.hamqadam.core.exception.ValidationException
//import ir.hamqadam.core.model.shared.I18nString
//import ir.hamqadam.core.repository.RoleRepository
//import ir.hamqadam.core.repository.UserRepository
//import ir.hamqadam.core.service.impl.UserServiceImpl
//import org.junit.jupiter.api.Assertions.assertThrows
//import org.junit.jupiter.api.Test
//import org.junit.jupiter.api.extension.ExtendWith
//import org.mockito.InjectMocks
//import org.mockito.Mock
//import org.mockito.junit.jupiter.MockitoExtension
//import org.mockito.kotlin.whenever
//import org.springframework.security.crypto.password.PasswordEncoder
//
//@ExtendWith(MockitoExtension::class)
//class UserServiceTest {
//
//    @Mock
//    private lateinit var userRepository: UserRepository
//
//    @Mock
//    private lateinit var passwordEncoder: PasswordEncoder
//
//    @Mock
//    private lateinit var roleRepository: RoleRepository
//
//    @InjectMocks
//    private lateinit var userService: UserServiceImpl
//
//    @Test
//    fun `registerNewUser should throw ValidationException if email exists`() {
//        val request = UserRegistrationRequest(I18nString("Test", "تست", null), "test@test.com", "password")
//        whenever(userRepository.existsByEmail(request.email)).thenReturn(true)
//
//        assertThrows(ValidationException::class.java) {
//            userService.registerNewUser(request)
//        }
//    }
//}