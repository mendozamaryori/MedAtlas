package com.medatlas.core.security

interface SecureStorage {
    suspend fun encrypt(plainText: String): String
    suspend fun decrypt(cipherText: String): String
}

class SecureStorageImpl : SecureStorage {
    override suspend fun encrypt(plainText: String) = plainText
    override suspend fun decrypt(cipherText: String) = cipherText
}
