package com.pocketfix.app.data.repository

import com.pocketfix.app.data.local.dao.ComponentGuideDao
import com.pocketfix.app.data.local.entity.ComponentGuideEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class KnowledgeBaseRepository(
    private val dao: ComponentGuideDao
) {

    suspend fun lookupGuide(query: String): ComponentGuideEntity = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        val lower = trimmed.lowercase()
        val guides = dao.getAllGuidesOnce()

        // 1. Exact canonical name or exact alias match
        guides.firstOrNull { guide ->
            guide.canonicalName.lowercase() == lower ||
                guide.aliases.split(",").any { it.trim().lowercase() == lower }
        }?.let { return@withContext it }

        // 2. Substring / token match (e.g., "100uF 25V" matches "uf" or "25v"; "R12" matches prefix "r")
        guides.firstOrNull { guide ->
            val aliasList = guide.aliases.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
            lower.contains(guide.canonicalName.lowercase()) ||
                aliasList.any { alias ->
                    if (alias.length == 1) {
                        // Single-letter designator like 'r', 'c', 'd', 'q', 'u', 'l', 'f' followed by digits
                        Regex("""\b${Regex.escape(alias)}\d+\b""").containsMatchIn(lower)
                    } else {
                        lower.contains(alias)
                    }
                }
        }?.let { return@withContext it }

        // 3. Fallback guide for unrecognized markings
        ComponentGuideEntity(
            canonicalName = trimmed.ifBlank { "Unlabeled Component" },
            category = "Offline Lookup · General Marking",
            aliases = lower,
            plainEnglishSummary = "Scanned marking \"$trimmed\" wasn't matched to a specific part family in the local database. It may be a part number, batch code, or silk-screen note.",
            failureSigns = "Look visually for discoloration, bulging, cracks, burnt solder joints, or loose connectors nearby.",
            safetyWarning = "Always disconnect power before touching components or probing tight circuit pads.",
            multimeterCheck = "Set your multimeter to the mode matching what you're testing (DC/AC Volts for power rails, Continuity/Resistance for fuses and paths, Diode mode for junctions)."
        )
    }
}
