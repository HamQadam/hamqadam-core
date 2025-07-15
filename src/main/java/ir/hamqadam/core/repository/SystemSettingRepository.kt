package ir.hamqadam.core.repository

import ir.hamqadam.core.model.SystemSetting
import org.springframework.data.mongodb.repository.MongoRepository
import java.util.Optional

@org.springframework.stereotype.Repository
interface SystemSettingRepository : MongoRepository<SystemSetting?, String?> {
    // String is the type of the ID (which is 'key')
    /**
     * Finds a system setting by its key.
     *
     * @param key The setting key.
     * @return An Optional containing the SystemSetting if found.
     */
    fun findByKey(key: String?): Optional<SystemSetting?>?
}
