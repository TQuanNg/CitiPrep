package com.wesleyng.citizenapp.data.util.resolver

import com.wesleyng.citizenapp.data.model.enums.Resolver

/**
 * Resolver for dynamic questions that need state-specific data
 */
interface DynamicAnswerResolver {
    /**
     * Resolve dynamic answer based on resolver type and zipcode
     * @param resolver The type of resolver (SENATOR, GOVERNOR, CAPITAL, etc.)
     * @param zipcode The user's zipcode
     * @return Resolved answer string
     */
    suspend fun resolve(resolver: Resolver, zipcode: String): String

    /**
     * Resolve template string by replacing placeholders with actual values
     * @param template The template string with placeholders (e.g., "{{SENATOR}}")
     * @param resolver The type of resolver
     * @param zipcode The user's zipcode
     * @return Resolved string with replaced values
     */
    suspend fun resolveTemplate(template: String, resolver: Resolver?, zipcode: String): String
}