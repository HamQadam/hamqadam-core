package ir.hamqadam.core.aop

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.Pointcut
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Aspect
@Component
class LoggingAspect {

    val logger: Logger = LoggerFactory.getLogger(LoggingAspect::class.java)

    @Pointcut("within(ir.hamqadam.core.features.*.service..*) || within(ir.hamqadam.core.features.*.controller..*)")
    fun applicationPackagePointcut() {}

    @Around("applicationPackagePointcut()")
    fun logAround(joinPoint: ProceedingJoinPoint): Any? {
        val signature = joinPoint.signature
        val className = signature.declaringTypeName
        val methodName = signature.name

        logger.info("Enter: {}.{}() with argument[s] = {}", className, methodName, joinPoint.args.joinToString())

        val startTime = System.currentTimeMillis()
        val result = try {
            joinPoint.proceed()
        } catch (e: Throwable) {
            logger.error("Exception in {}.{}() with cause = '{}' and exception = '{}'", className, methodName, e.cause, e.message)
            throw e
        }
        val endTime = System.currentTimeMillis()

        logger.info("Exit: {}.{}() with result = {}. Execution time = {} ms", className, methodName, result, endTime - startTime)
        return result
    }
}