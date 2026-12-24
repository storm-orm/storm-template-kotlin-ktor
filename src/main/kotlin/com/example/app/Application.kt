package com.example.app

import com.example.app.repository.CityRepository
import com.example.app.repository.UserRepository
import com.example.app.service.UserService
import com.example.app.web.configureRouting
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.di.dependencies
import io.ktor.server.plugins.statuspages.StatusPages
import org.flywaydb.core.Flyway
import st.orm.ktor.Storm
import st.orm.ktor.stormIntegrityViolations

/**
 * The application module, named from application.conf and started by Ktor's EngineMain.
 */
fun Application.module() {
    configureStorm()
    configureDependencies()
    install(ContentNegotiation) { json() }
    configureErrorHandling()
    configureRouting()
}

/**
 * One plugin is the whole setup: it builds the connection pool from the storm.datasource section of
 * application.conf, registers the ORMTemplate and every repository it finds in the dependency
 * container, and validates every entity against the live schema at startup, failing fast on a
 * mismatch. The migration hook runs Flyway first, so validation sees the migrated schema.
 */
private fun Application.configureStorm() {
    install(Storm) {
        migration { Flyway.configure().dataSource(it).load().migrate() }
    }
}

/**
 * A write the database refuses for a constraint answers the client by itself: a second user with
 * the same email is a 409 with a JSON body naming the field, not a 500.
 */
private fun Application.configureErrorHandling() {
    install(StatusPages) { stormIntegrityViolations() }
}

private fun Application.configureDependencies() {
    dependencies {
        provide { UserService(resolve<UserRepository>(), resolve<CityRepository>()) }
    }
}
