/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.script.remapper

import kotlinx.coroutines.runBlocking
import net.naste.Naste.CLIENT_CLOUD
import net.naste.file.FileManager.dir
import net.naste.utils.client.ClientUtils.LOGGER
import net.naste.utils.io.Downloader
import net.naste.utils.io.isEmpty
import net.naste.utils.io.sha256
import java.io.File

/**
 * A srg remapper
 *
 * @author Naste
 */
object Remapper {

    private const val SRG_NAME = "stable_22"
    private const val DOWNLOAD_ATTEMPTS = 3
    private val srgFile = File(dir, "mcp-$SRG_NAME.srg")
    private val sha256File = File(dir, "mcp-$SRG_NAME.srg.sha256")

    /** Whether a checksum file is available to validate downloads against */
    private val hasChecksum
        get() = sha256File.isFile && !sha256File.isEmpty

    var mappingsLoaded = false
        private set

    private val fields = hashMapOf<String, HashMap<String, String>>()
    private val methods = hashMapOf<String, HashMap<String, String>>()

    /**
     * Load srg
     */
    fun loadSrg() {
        if (mappingsLoaded) return

        synchronized(this) {
            if (mappingsLoaded) return

            mappingsLoaded = false

            // Download sha256 file
            if (!sha256File.exists() || !sha256File.isFile || sha256File.isEmpty) {
                sha256File.createNewFile()

                Downloader.downloadWholeFile("$CLIENT_CLOUD/srgs/mcp-$SRG_NAME.srg.sha256", sha256File)
                LOGGER.info("[Remapper] Downloaded $SRG_NAME sha256.")
            }

            // Check if srg file is already downloaded
            if (!srgFile.exists() || !hashMatches(srgFile, sha256File)) {
                downloadSrg()
            }

            // A truncated or corrupt download must never take the whole client down
            if (srgFile.isFile && hasChecksum && !hashMatches(srgFile, sha256File)) {
                LOGGER.warn("[Remapper] SRG file is incomplete or corrupt, remapper disabled.")
                srgFile.delete()

                return
            }

            if (!srgFile.isFile) {
                LOGGER.warn("[Remapper] SRG file is missing, remapper disabled.")

                return
            }

            // Load srg
            parseSrg()

            mappingsLoaded = true

            LOGGER.info("[Remapper] Successfully loaded SRG mappings.")
        }
    }

    /**
     * Download the SRG file, validating each attempt against its checksum.
     *
     * A partial response (dropped connection, short read) used to leave a truncated
     * file behind; validating before moving it into place keeps that garbage out of
     * the parser.
     */
    private fun downloadSrg() {
        repeat(DOWNLOAD_ATTEMPTS) { attempt ->
            val tempFile = File(dir, "mcp-$SRG_NAME.srg.part")

            try {
                tempFile.delete()

                runBlocking {
                    Downloader.download("$CLIENT_CLOUD/srgs/mcp-$SRG_NAME.srg", tempFile)
                }

                val valid = if (hasChecksum) {
                    hashMatches(tempFile, sha256File)
                } else {
                    tempFile.isFile && !tempFile.isEmpty
                }

                if (valid) {
                    if (srgFile.exists() && !srgFile.delete()) {
                        LOGGER.warn("[Remapper] Could not delete the outdated SRG file.")
                    }

                    if (tempFile.renameTo(srgFile)) {
                        LOGGER.info("[Remapper] Downloaded $SRG_NAME.")

                        return
                    }

                    LOGGER.warn("[Remapper] Could not move the downloaded SRG file.")
                    tempFile.copyTo(srgFile, overwrite = true)
                    tempFile.delete()

                    return
                }

                LOGGER.warn("[Remapper] Attempt ${attempt + 1}: downloaded $SRG_NAME is incomplete.")
            } catch (e: Exception) {
                LOGGER.warn("[Remapper] Attempt ${attempt + 1}: failed to download $SRG_NAME - ${e.message}")
            } finally {
                tempFile.delete()
            }
        }

        LOGGER.warn("[Remapper] Could not download a valid $SRG_NAME, remapper disabled.")
    }

    private fun hashMatches(srgFile: File, sha256File: File): Boolean {
        if (!sha256File.exists()) {
            LOGGER.warn("[Remapper] No sha256 file found.")
            return false
        }

        // Generate SHA-256 hash of file content
        val hash = srgFile.sha256()

        // sha265sum mcp-stable_22.srg
        // -> a8486671a5e85153773eaac313f8babd1913b41524b45e92d42e6cf019e658eb  mcp-stable_22.srg
        val sha256 = sha256File.readText().substringBefore(' ')

        return sha256 == hash
    }

    private fun parseSrg() {
        srgFile.forEachLine {
            val args = it.split(' ')

            when {
                it.startsWith("FD:") -> {
                    if (args.size < 3) return@forEachLine

                    val name = args[1]
                    val srg = args[2]

                    val className = name.substringBeforeLast('/').replace('/', '.')
                    val fieldName = name.substringAfterLast('/')
                    val fieldSrg = srg.substringAfterLast('/')

                    fields.getOrPut(className, ::HashMap)[fieldSrg] = fieldName
                }

                it.startsWith("MD:") -> {
                    if (args.size < 4) return@forEachLine

                    val name = args[1]
                    val desc = args[2]
                    val srg = args[3]

                    val className = name.substringBeforeLast('/').replace('/', '.')
                    val methodName = name.substringAfterLast('/')
                    val methodSrg = srg.substringAfterLast('/')

                    methods.getOrPut(className, ::HashMap)[methodSrg + desc] = methodName
                }
            }
        }
    }

    /**
     * Remap field
     */
    fun remapField(clazz : Class<*>, name : String) =
        fields[clazz.name]?.get(name) ?: name

    /**
     * Remap method
     */
    fun remapMethod(clazz : Class<*>, name : String, desc : String) =
        methods[clazz.name]?.get(name + desc) ?: name
}
