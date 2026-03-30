package com.wesleyng.citizenapp.data.util.resolver

import com.wesleyng.citizenapp.data.model.enums.Resolver
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of DynamicAnswerResolver
 * Resolves dynamic questions based on user's state information
 */
@Singleton
class DynamicAnswerResolverImpl @Inject constructor(
    private val stateDataProvider: StateDataProvider,
) : DynamicAnswerResolver {

    override suspend fun resolve(resolver: Resolver, zipcode: String): String {
        // Handle national-level resolvers (don't require zipcode)
        return when (resolver) {
            Resolver.PRESIDENT -> {
                stateDataProvider.getPresident().ifEmpty { "Unknown" }
            }
            Resolver.VICE_PRESIDENT -> {
                stateDataProvider.getVicePresident().ifEmpty { "Unknown" }
            }
            Resolver.SPEAKER -> {
                stateDataProvider.getSpeaker().ifEmpty { "Unknown" }
            }
            Resolver.CHIEF_JUSTICE -> {
                stateDataProvider.getChiefJustice().ifEmpty { "Unknown" }
            }
            // ...existing state-level resolvers...
            else -> {
                val stateInfo = stateDataProvider.getStateByZipcode(zipcode)
                    ?: return "Unknown"

                when (resolver) {
                    Resolver.SENATOR -> {
                        stateInfo.senators.joinToString(" or ")
                    }
                    Resolver.GOVERNOR -> {
                        stateInfo.governor
                    }
                    Resolver.CAPITAL -> {
                        stateInfo.capital
                    }
                    Resolver.REPRESENTATIVE -> {
                        stateInfo.representative ?: "Your U.S. Representative"
                    }
                    else -> "Unknown"
                }
            }
        }
    }

    override suspend fun resolveTemplate(template: String, resolver: Resolver?, zipcode: String): String {
        if (resolver == null) {
            return template
        }

        val resolvedValue = resolve(resolver, zipcode)

        // Replace placeholders
        return template
            .replace("{{SENATOR}}", resolvedValue)
            .replace("{{GOVERNOR}}", resolvedValue)
            .replace("{{CAPITAL}}", resolvedValue)
            .replace("{{REPRESENTATIVE}}", resolvedValue)
            .replace("{{PRESIDENT}}", resolvedValue)
            .replace("{{VICE_PRESIDENT}}", resolvedValue)
            .replace("{{SPEAKER}}", resolvedValue)
            .replace("{{CHIEF_JUSTICE}}", resolvedValue)
    }
}