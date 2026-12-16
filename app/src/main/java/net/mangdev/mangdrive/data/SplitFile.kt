package net.mangdev.mangdrive.data

import java.io.File
import java.io.RandomAccessFile

/**
 * MangDrive large-file splitting: files above Telegram's 2 GB cap are
 * uploaded as sequential parts named `<name>.mangpart001`, `002`, ...
 * Downloading part 001 reassembles all parts into the original file.
 */
object SplitFile {
    const val PART_SIZE: Long = 1_900_000_000L
    private val PART_REGEX = Regex("""^(.*)\.mangpart(\d{3})$""")

    fun needsSplit(sizeBytes: Long): Boolean = sizeBytes > PART_SIZE

    fun partName(originalName: String, index: Int): String =
        "$originalName.mangpart%03d".format(index)

    /** Returns (originalName, partIndex) or null when not a part. */
    fun parsePart(name: String): Pair<String, Int>? {
        val match = PART_REGEX.matchEntire(name) ?: return null
        return match.groupValues[1] to match.groupValues[2].toInt()
    }

    /** Splits [source] into part files inside [outDir]. */
    fun split(source: File, outDir: File): List<File> {
        outDir.mkdirs()
        val parts = mutableListOf<File>()
        RandomAccessFile(source, "r").use { input ->
            var index = 1
            var remaining = source.length()
            val buffer = ByteArray(1024 * 1024)
            while (remaining > 0) {
                val part = File(outDir, partName(source.name, index))
                part.outputStream().use { output ->
                    var partRemaining = minOf(PART_SIZE, remaining)
                    while (partRemaining > 0) {
                        val read = input.read(
                            buffer, 0,
                            minOf(buffer.size.toLong(), partRemaining).toInt(),
                        )
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        partRemaining -= read
                        remaining -= read
                    }
                }
                parts.add(part)
                index++
            }
        }
        return parts
    }

    /** Concatenates [parts] in order into [destination]. */
    fun join(parts: List<File>, destination: File) {
        destination.parentFile?.mkdirs()
        destination.outputStream().use { output ->
            parts.forEach { part ->
                part.inputStream().use { it.copyTo(output) }
            }
        }
    }
}
