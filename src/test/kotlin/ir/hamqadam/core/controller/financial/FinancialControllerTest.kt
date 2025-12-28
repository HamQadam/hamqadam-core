//package ir.hamqadam.core.controller.financial
//
//import com.fasterxml.jackson.databind.ObjectMapper
//import ir.hamqadam.core.features.financial.dto.ExpenseCreationRequest
//import ir.hamqadam.core.features.financial.service.FinancialService
//import ir.hamqadam.core.features.identity.model.User
//import ir.hamqadam.core.features.identity.repository.UserRepository
//import ir.hamqadam.core.features.workflow.model.Project
//import ir.hamqadam.core.features.workflow.repository.ProjectRepository
//import ir.hamqadam.core.security.permissions.FinancialSecurityService
//import ir.hamqadam.core.share.model.I18nString
//import org.junit.jupiter.api.BeforeEach
//import org.junit.jupiter.api.Test
//import org.mockito.kotlin.mock
//import org.mockito.kotlin.whenever
//import org.springframework.beans.factory.annotation.Autowired
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
//import org.springframework.boot.test.context.SpringBootTest
//import org.springframework.boot.test.mock.mockito.MockBean
//import org.springframework.http.MediaType
//import org.springframework.security.test.context.support.WithMockUser
//import org.springframework.test.web.servlet.MockMvc
//import org.springframework.test.web.servlet.patch
//import org.springframework.test.web.servlet.post
//import org.springframework.transaction.annotation.Transactional
//import java.math.BigDecimal
//import java.time.Instant
//import java.util.UUID
//
//@SpringBootTest
//@AutoConfigureMockMvc
//@Transactional
//class FinancialControllerTest @Autowired constructor(
//    private val mockMvc: MockMvc,
//    private val objectMapper: ObjectMapper,
//    private val userRepository: UserRepository,
//    private val projectRepository: ProjectRepository,
//    private val financialService: FinancialService
//) {
//    @MockBean
//    private lateinit var financialSecurityService: FinancialSecurityService
//
//    private lateinit var testUser: User
//    private lateinit var testProject: Project
//
//    @BeforeEach
//    fun setup() {
//        userRepository.deleteAll()
//        projectRepository.deleteAll()
//        testUser = userRepository.save(User(email = "finance.user@example.com", fullName = I18nString("Finance User", "", "")))
//        testProject = projectRepository.save(Project(name = I18nString("Finance Project", "", ""), descriptivePost = mock(), owner = testUser))
//    }
//
//    @Test
//    @WithMockUser(username = "finance.user@example.com", authorities = ["expense:create"])
//    fun `createExpense should return 201 Created for authorized user`() {
//        val request = ExpenseCreationRequest(
//            parentEntityId = testProject.id,
//            parentEntityType = "PROJECT",
//            amount = BigDecimal("150.50"),
//            description = "Project expenses",
//            transactionDate = Instant.now(),
//            shares = null
//        )
//
//        mockMvc.post("/api/v1/financials/expenses") {
//            contentType = MediaType.APPLICATION_JSON
//            content = objectMapper.writeValueAsString(request)
//        }.andExpect {
//            status { isCreated() }
//            jsonPath("$.isSuccess") { value(true) }
//            jsonPath("$.data.description") { value("Project expenses") }
//            jsonPath("$.data.submittedBy.id") { value(testUser.id.toString()) }
//        }
//    }
//
//    @Test
//    @WithMockUser(username = "finance.user@example.com", authorities = ["expense:approve"])
//    fun `approveExpense should return 403 Forbidden when security service returns false`() {
//        // ARRANGE
//        val expenseId = UUID.randomUUID()
//        // Simulate that the security check fails
//        whenever(financialSecurityService.canApproveExpense(expenseId, "finance.user@example.com")).thenReturn(false)
//
//        // ACT & ASSERT
//        mockMvc.patch("/api/v1/financials/expenses/$expenseId/approve")
//            .andExpect {
//                status { isForbidden() }
//            }
//    }
//
//    @Test
//    @WithMockUser(username = "finance.user@example.com", authorities = ["expense:approve"])
//    fun `approveExpense should return 200 OK when security service returns true`() {
//        // ARRANGE
//        val expense = financialService.createExpense(
//            ExpenseCreationRequest(testProject.id, "PROJECT", BigDecimal("100"), "Test", Instant.now(), null),
//            testUser
//        )
//        // Simulate that the security check passes
//        whenever(financialSecurityService.canApproveExpense(expense.id, "finance.user@example.com")).thenReturn(true)
//
//        // ACT & ASSERT
//        mockMvc.patch("/api/v1/financials/expenses/${expense.id}/approve")
//            .andExpect {
//                status { isOk() }
//                jsonPath("$.data.status") { value("APPROVED") }
//            }
//    }
//}