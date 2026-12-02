package com.vitairos.vitairosm.util

import java.security.MessageDigest
import java.security.SecureRandom

object Hash {
    fun nuevaSal(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun sha256(texto: String, sal: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest((sal + texto).toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun coincide(texto: String, sal: String, hash: String): Boolean =
        MessageDigest.isEqual(sha256(texto, sal).toByteArray(), hash.toByteArray())
}