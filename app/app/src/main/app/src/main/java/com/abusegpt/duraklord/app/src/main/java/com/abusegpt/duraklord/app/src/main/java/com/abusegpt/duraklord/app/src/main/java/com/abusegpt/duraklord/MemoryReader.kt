package com.abusegpt.duraklord

import java.io.RandomAccessFile

object MemoryReader {

    data class Region(val start: Long, val end: Long, val perms: String, val path: String)

    fun maps(pid: Int): List<Region> {
        val out = ArrayList<Region>()
        val f = try { RandomAccessFile("/proc/$pid/maps", "r") } catch (e: Exception) { return out }
        f.use {
            var line: String?
            while (it.readLine().also { l -> line = l } != null) {
                val l = line ?: continue
                val parts = l.split(" ", limit = 6)
                if (parts.size < 2) continue
                val range = parts[0].split("-")
                if (range.size != 2) continue
                try {
                    out.add(Region(
                        range[0].toLong(16),
                        range[1].toLong(16),
                        parts[1],
                        parts.getOrNull(5) ?: ""
                    ))
                } catch (_: Exception) {}
            }
        }
        return out
    }

    fun read(pid: Int, addr: Long, len: Int): ByteArray? {
        return try {
            RandomAccessFile("/proc/$pid/mem", "r").use { raf ->
                raf.seek(addr)
                val buf = ByteArray(len)
                raf.readFully(buf)
                buf
            }
        } catch (e: Exception) { null }
    }

    fun write(pid: Int, addr: Long, data: ByteArray): Boolean {
        return try {
            RandomAccessFile("/proc/$pid/mem", "rw").use { raf ->
                raf.seek(addr)
                raf.write(data)
            }
            true
        } catch (e: Exception) { false }
    }

    fun readInt(pid: Int, addr: Long): Int? =
        read(pid, addr, 4)?.let {
            (it[0].toInt() and 0xFF) or
            ((it[1].toInt() and 0xFF) shl 8) or
            ((it[2].toInt() and 0xFF) shl 16) or
            ((it[3].toInt() and 0xFF) shl 24)
        }

    fun findPid(packageName: String): Int? {
        return try {
            val p = Runtime.getRuntime().exec(arrayOf("sh", "-c", "pidof $packageName"))
            val s = p.inputStream.bufferedReader().readLine()?.trim()
            s?.split(" ")?.firstOrNull()?.toIntOrNull()
        } catch (e: Exception) { null }
    }
}
