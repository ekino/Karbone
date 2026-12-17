/*
 * Copyright (c) 2026 ekino (https://www.ekino.com/)
 */
package com.ekino.oss.karbone.internal.http

import com.ekino.oss.karbone.Karbone
import com.ekino.oss.karbone.blocking.blocking
import com.sun.net.httpserver.HttpServer
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ForkJoinPool
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.locks.LockSupport
import kotlin.concurrent.thread

class JdkHttpTransportSpec :
  ShouldSpec(
    {
      should("complete requests while every common pool worker is blocked") {
        val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)
        server.createContext("/status") { exchange ->
          val body =
            """{"success":true,"code":200,"message":"OK","version":"5.8.0"}""".toByteArray()
          exchange.responseHeaders.set("Content-Type", "application/json")
          exchange.sendResponseHeaders(200, body.size.toLong())
          exchange.responseBody.use { it.write(body) }
        }
        server.start()
        val commonPool = ForkJoinPool.commonPool()
        val release = AtomicBoolean(false)
        val occupied = CountDownLatch(commonPool.parallelism)
        try {
          // Park every common pool worker without telling the pool, as a runBlocking caller does.
          repeat(commonPool.parallelism) {
            commonPool.execute {
              occupied.countDown()
              while (!release.get()) LockSupport.parkNanos(1_000_000)
            }
          }
          occupied.await(5, TimeUnit.SECONDS) shouldBe true

          val karbone = Karbone.onPremise("http://localhost:${server.address.port}").blocking()
          val result = CompletableFuture<Boolean>()
          thread { result.complete(runCatching { karbone.status() }.isSuccess) }

          result.get(10, TimeUnit.SECONDS) shouldBe true
        } finally {
          release.set(true)
          server.stop(0)
        }
      }
    },
  )
