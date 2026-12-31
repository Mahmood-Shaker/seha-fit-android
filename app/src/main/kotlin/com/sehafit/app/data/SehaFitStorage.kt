package com.sehafit.app.data

import com.sehafit.app.model.SehaFitState
import kotlinx.serialization.json.Json
import java.io.File

interface SehaFitStorage {
    fun load(): SehaFitState?
    fun save(state: SehaFitState)
}

class FileSehaFitStorage(private val file: File) : SehaFitStorage {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    override fun load(): SehaFitState? {
        if (!file.exists()) return null
        return runCatching {
            val content = file.readText(Charsets.UTF_8)
            json.decodeFromString(SehaFitState.serializer(), content)
        }.getOrNull()
    }

    override fun save(state: SehaFitState) {
        runCatching {
            file.parentFile?.mkdirs()
            val encoded = json.encodeToString(SehaFitState.serializer(), state)
            val tmpFile = File(file.parentFile, "${file.name}.tmp")
            tmpFile.writeText(encoded, Charsets.UTF_8)
            if (!tmpFile.renameTo(file)) {
                file.writeText(encoded, Charsets.UTF_8)
                tmpFile.delete()
            }
        }
    }
}

class InMemorySehaFitStorage(
    private var cached: SehaFitState? = null
) : SehaFitStorage {
    override fun load(): SehaFitState? = cached
    override fun save(state: SehaFitState) {
        cached = state
    }
}
