package com.example.app.service

import com.example.app.model.City
import com.example.app.model.User
import com.example.app.repository.CityRepository
import com.example.app.repository.UserRepository
import st.orm.template.transaction
import java.time.LocalDate

/**
 * The application's one service. Transactions are opened here rather than in the web layer:
 * `transaction { }` is coroutine-native, so every Storm call inside it, on any dispatcher, runs on
 * the transaction's connection and commits or rolls back with the block.
 */
class UserService(
    private val userRepository: UserRepository,
    private val cityRepository: CityRepository
) {

    /** Everyone living in the named city. A read-only transaction; the database is told so. */
    suspend fun findInCity(cityName: String): List<User> = transaction(readOnly = true) {
        userRepository.findByCityName(cityName)
    }

    /**
     * Registers a user, creating the city on first use. Both writes are in one transaction, so a
     * failure leaves neither behind.
     */
    suspend fun register(
        email: String,
        birthDate: LocalDate?,
        street: String,
        postalCode: String,
        cityName: String
    ): User = transaction {
        val city = cityRepository.findByName(cityName) ?: cityRepository.insertAndFetch(City(name = cityName))
        userRepository.insertAndFetch(
            User(email = email, birthDate = birthDate, street = street, postalCode = postalCode, city = city)
        )
    }
}
