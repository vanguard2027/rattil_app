package com.example.data.remote

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.local.SessionManager
import com.example.data.model.LoginRequest
import com.example.data.model.UserDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.net.ServerSocket
import java.net.Socket
import java.nio.charset.StandardCharsets
import java.util.concurrent.CountDownLatch
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

@RunWith(AndroidJUnit4::class)
class RattilApi401InstrumentedTest {
  private val context: Context = ApplicationProvider.getApplicationContext()
  private lateinit var server: LocalHttpTestServer
  private lateinit var sessionManager: SessionManager
  private lateinit var apiClient: RattilApiClient

  @Before
  fun setUp() = runBlocking {
    sessionManager = SessionManager(context)
    sessionManager.clearSession()
    server = LocalHttpTestServer()
    server.start()
    sessionManager.updateBaseUrl(server.url("/api/v1/"))
    apiClient = RattilApiClient(sessionManager)
  }

  @After
  fun tearDown() = runBlocking {
    sessionManager.clearSession()
    server.close()
  }

  @Test
  fun login401DoesNotExpireThePreviouslyStoredSession() = runBlocking {
    sessionManager.saveSession("old-login-session", testUser)
    val requestSeen = LinkedBlockingQueue<LocalHttpTestServer.Request>()
    server.handler = { request -> requestSeen.offer(request); 401 }

    val result = runCatching { apiClient.apiService.login(LoginRequest("test_user", "test-password")) }
    val request = requestSeen.poll(5, TimeUnit.SECONDS)

    assertTrue(result.isFailure)
    assertNotNull(request)
    assertEquals("POST", request!!.method)
    assertEquals("/api/v1/auth/login", request.path)
    assertEquals("old-login-session", sessionManager.peekToken())
    assertNull(withTimeoutOrNull(150) { sessionManager.sessionExpiredEvents.first() })
  }

  @Test
  fun simultaneousProtected401ResponsesQueueOneEventAndCleanTheSessionOnce() = runBlocking {
    val count = 6
    sessionManager.saveSession("parallel-session", testUser)
    val arrived = CountDownLatch(count)
    val release = CountDownLatch(1)
    server.handler = {
      arrived.countDown()
      if (arrived.await(5, TimeUnit.SECONDS)) release.countDown()
      if (release.await(5, TimeUnit.SECONDS)) 401 else 504
    }

    val results = (0 until count).map {
      async(Dispatchers.IO) { runCatching { apiClient.apiService.me() } }
    }.awaitAll()

    assertTrue(results.all { it.isFailure })
    val event = withTimeout(2_000) { sessionManager.sessionExpiredEvents.first() }
    assertEquals("parallel-session", event.token)
    assertNull(sessionManager.peekToken())
    assertTrue(sessionManager.clearSessionIfExpired(event.token))
    assertFalse(sessionManager.clearSessionIfExpired(event.token))
    assertNull(withTimeoutOrNull(150) { sessionManager.sessionExpiredEvents.first() })
  }

  @Test
  fun late401FromAnOldTokenCannotClearANewerSession() = runBlocking {
    sessionManager.saveSession("old-session", testUser)
    val requestArrived = CountDownLatch(1)
    val releaseResponse = CountDownLatch(1)
    val capturedAuthorization = AtomicReference<String?>()
    server.handler = { request ->
      capturedAuthorization.set(request.headers["authorization"])
      requestArrived.countDown()
      if (releaseResponse.await(5, TimeUnit.SECONDS)) 401 else 504
    }

    val oldRequest = async(Dispatchers.IO) { runCatching { apiClient.apiService.me() } }
    assertTrue("Old request did not reach local HTTP server", requestArrived.await(5, TimeUnit.SECONDS))
    sessionManager.saveSession("new-session", testUser.copy(id = 2))
    releaseResponse.countDown()
    assertTrue(oldRequest.await().isFailure)

    assertEquals("Bearer old-session", capturedAuthorization.get())
    assertEquals("new-session", sessionManager.peekToken())
    assertNull(withTimeoutOrNull(150) { sessionManager.sessionExpiredEvents.first() })
  }

  @Test
  fun repositoryLogoutClearsLocallyWhenServerIsOffline() = runBlocking {
    sessionManager.saveSession("offline-logout-session", testUser)
    server.close()

    val result = RattilRepository(apiClient, sessionManager).logout()

    assertTrue(result is ApiResult.Error)
    assertEquals(ApiErrorKind.NETWORK, (result as ApiResult.Error).kind)
    assertNull(sessionManager.peekToken())
  }

  private class LocalHttpTestServer : AutoCloseable {
    data class Request(val method: String, val path: String, val headers: Map<String, String>, val body: String)

    private val socket = ServerSocket(0, 50, java.net.InetAddress.getByName("localhost"))
    @Volatile var handler: (Request) -> Int = { 404 }
    private val workers = java.util.concurrent.Executors.newCachedThreadPool()
    @Volatile private var stopped = false

    fun start() {
      Thread({
        while (!stopped) {
          try {
            val connection = socket.accept()
            workers.execute { serve(connection) }
          } catch (_: java.net.SocketException) {
            if (!stopped) throw IllegalStateException("Local test HTTP server stopped unexpectedly")
          }
        }
      }, "rattil-local-http-accept").apply { isDaemon = true }.start()
    }

    fun url(path: String): String = "http://localhost:${socket.localPort}$path"

    private fun serve(connection: Socket) {
      connection.use { client ->
        try {
          val input = BufferedInputStream(client.getInputStream())
          val requestLine = readAsciiLine(input) ?: return
          val requestParts = requestLine.split(' ', limit = 3)
          if (requestParts.size < 2) return
          val headers = linkedMapOf<String, String>()
          while (true) {
            val line = readAsciiLine(input) ?: return
            if (line.isEmpty()) break
            val separator = line.indexOf(':')
            if (separator > 0) headers[line.substring(0, separator).trim().lowercase()] = line.substring(separator + 1).trim()
          }
          val contentLength = headers["content-length"]?.toIntOrNull() ?: 0
          val bodyBytes = ByteArray(contentLength)
          var offset = 0
          while (offset < bodyBytes.size) {
            val read = input.read(bodyBytes, offset, bodyBytes.size - offset)
            if (read < 0) return
            offset += read
          }
          val request = Request(
            method = requestParts[0],
            path = requestParts[1],
            headers = headers,
            body = String(bodyBytes, StandardCharsets.UTF_8),
          )
          val status = handler(request)
          val reason = if (status == 401) "Unauthorized" else if (status == 504) "Gateway Timeout" else "Not Found"
          val responseBody = "{\"message\":\"Unauthenticated\"}".toByteArray(StandardCharsets.UTF_8)
          val output = client.getOutputStream()
          output.write(
            ("HTTP/1.1 $status $reason\r\nContent-Type: application/json\r\n" +
              "Content-Length: ${responseBody.size}\r\nConnection: close\r\n\r\n").toByteArray(StandardCharsets.US_ASCII),
          )
          output.write(responseBody)
          output.flush()
        } catch (_: java.io.IOException) {
          // The client can cancel while a barrier response is being released.
        }
      }
    }

    private fun readAsciiLine(input: BufferedInputStream): String? {
      val line = ByteArrayOutputStream()
      while (true) {
        val value = input.read()
        if (value < 0) return if (line.size() == 0) null else line.toString("US-ASCII")
        if (value == '\n'.code) break
        if (value != '\r'.code) line.write(value)
      }
      return line.toString("US-ASCII")
    }

    override fun close() {
      stopped = true
      socket.close()
      workers.shutdownNow()
    }
  }

  private companion object {
    val testUser = UserDto(1, "Test User", "test_user", "student")
  }
}
