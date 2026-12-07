package com.example.data.local

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.GeneralSecurityException
import java.security.InvalidAlgorithmParameterException
import java.security.KeyStore
import java.security.UnrecoverableKeyException
import javax.crypto.AEADBadTagException
import javax.crypto.BadPaddingException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.CancellationException

sealed class TokenCipherException(message: String, cause: Throwable? = null) : Exception(message, cause)

class TokenKeyMissingException(cause: Throwable? = null) :
  TokenCipherException("Android Keystore token key is missing", cause)

class TokenKeyPermanentlyInvalidException(cause: Throwable? = null) :
  TokenCipherException("Android Keystore token key is permanently invalid", cause)

class InvalidEncryptedTokenException(cause: Throwable? = null) :
  TokenCipherException("Stored token ciphertext is invalid", cause)

class TransientTokenCipherException(cause: Throwable? = null) :
  TokenCipherException("Android Keystore is temporarily unavailable", cause)

class AndroidKeystoreTokenCipher(
  private val alias: String = DEFAULT_ALIAS,
) : SessionTokenCipher {
  override fun encrypt(token: String): EncryptedToken {
    require(token.isNotEmpty()) { "Token must not be empty" }
    return try {
      encryptWithKey(getOrCreateKey(), token)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is KeyPermanentlyInvalidatedException || e is UnrecoverableKeyException) {
        // Encryption is only called when saving a fresh or legacy plaintext token. Replacing an
        // irrecoverable alias here cannot destroy the sole copy of an already encrypted token.
        try {
          deleteKey()
          encryptWithKey(createKey(), token)
        } catch (retry: CancellationException) {
          throw retry
        } catch (retry: Exception) {
          throw classify(retry)
        }
      } else {
        throw classify(e)
      }
    }
  }

  override fun decrypt(encryptedToken: EncryptedToken): String {
    return try {
      val iv = try {
        Base64.decode(encryptedToken.iv, Base64.NO_WRAP)
      } catch (e: IllegalArgumentException) {
        throw InvalidEncryptedTokenException(e)
      }
      if (iv.size != GCM_IV_LENGTH_BYTES) throw InvalidEncryptedTokenException()
      val ciphertext = try {
        Base64.decode(encryptedToken.ciphertext, Base64.NO_WRAP)
      } catch (e: IllegalArgumentException) {
        throw InvalidEncryptedTokenException(e)
      }
      val cipher = Cipher.getInstance(TRANSFORMATION)
      cipher.init(Cipher.DECRYPT_MODE, getExistingKey(), GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
      cipher.doFinal(ciphertext).toString(Charsets.UTF_8)
    } catch (e: CancellationException) {
      throw e
    } catch (e: TokenCipherException) {
      throw e
    } catch (e: AEADBadTagException) {
      throw InvalidEncryptedTokenException(e)
    } catch (e: BadPaddingException) {
      throw InvalidEncryptedTokenException(e)
    } catch (e: InvalidAlgorithmParameterException) {
      throw InvalidEncryptedTokenException(e)
    } catch (e: Exception) {
      throw classify(e)
    }
  }

  private fun encryptWithKey(key: SecretKey, token: String): EncryptedToken {
    val cipher = Cipher.getInstance(TRANSFORMATION)
    cipher.init(Cipher.ENCRYPT_MODE, key)
    return EncryptedToken(
      ciphertext = Base64.encodeToString(cipher.doFinal(token.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP),
      iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP),
    )
  }

  private fun getOrCreateKey(): SecretKey {
    val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    val existing = try {
      keyStore.getKey(alias, null) as? SecretKey
    } catch (e: UnrecoverableKeyException) {
      throw e
    }
    return existing ?: createKey()
  }

  private fun getExistingKey(): SecretKey {
    val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    return try {
      keyStore.getKey(alias, null) as? SecretKey ?: throw TokenKeyMissingException()
    } catch (e: TokenCipherException) {
      throw e
    } catch (e: UnrecoverableKeyException) {
      throw e
    }
  }

  private fun createKey(): SecretKey {
    val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
    generator.init(
      KeyGenParameterSpec.Builder(
        alias,
        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
      )
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        .setKeySize(KEY_SIZE_BITS)
        .setRandomizedEncryptionRequired(true)
        .build(),
    )
    return generator.generateKey()
  }

  private fun deleteKey() {
    KeyStore.getInstance(ANDROID_KEYSTORE).apply {
      load(null)
      deleteEntry(alias)
    }
  }

  private fun classify(error: Exception): TokenCipherException = when (error) {
    is TokenCipherException -> error
    is KeyPermanentlyInvalidatedException, is UnrecoverableKeyException -> TokenKeyPermanentlyInvalidException(error)
    is GeneralSecurityException -> TransientTokenCipherException(error)
    else -> TransientTokenCipherException(error)
  }

  private companion object {
    const val DEFAULT_ALIAS = "rattil_session_token_v1"
    const val ANDROID_KEYSTORE = "AndroidKeyStore"
    const val TRANSFORMATION = "AES/GCM/NoPadding"
    const val KEY_SIZE_BITS = 256
    const val GCM_TAG_LENGTH_BITS = 128
    const val GCM_IV_LENGTH_BYTES = 12
  }
}
