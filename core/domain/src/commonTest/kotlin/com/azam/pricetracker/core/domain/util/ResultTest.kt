package com.azam.pricetracker.core.domain.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ResultTest {

    @Test
    fun `map transforms success value`() {
        val result: Result<Int, DataError.Connection> = Result.Success(42)
        val mapped = result.map { it * 2 }
        assertIs<Result.Success<Int>>(mapped)
        assertEquals(84, mapped.data)
    }

    @Test
    fun `map preserves failure`() {
        val result: Result<Int, DataError.Connection> = Result.Failure(DataError.Connection.NOT_CONNECTED)
        val mapped = result.map { it * 2 }
        assertIs<Result.Failure<DataError.Connection>>(mapped)
        assertEquals(DataError.Connection.NOT_CONNECTED, mapped.error)
    }

    @Test
    fun `onSuccess executes action for success`() {
        var captured = 0
        val result: Result<Int, DataError.Connection> = Result.Success(42)
        result.onSuccess { captured = it }
        assertEquals(42, captured)
    }

    @Test
    fun `onSuccess does not execute action for failure`() {
        var captured = 0
        val result: Result<Int, DataError.Connection> = Result.Failure(DataError.Connection.UNKNOWN)
        result.onSuccess { captured = it }
        assertEquals(0, captured)
    }

    @Test
    fun `onFailure executes action for failure`() {
        var captured: DataError.Connection? = null
        val result: Result<Int, DataError.Connection> = Result.Failure(DataError.Connection.CONNECTION_LOST)
        result.onFailure { captured = it }
        assertEquals(DataError.Connection.CONNECTION_LOST, captured)
    }

    @Test
    fun `asEmptyResult maps success to Unit`() {
        val result: Result<Int, DataError.Connection> = Result.Success(42)
        val empty = result.asEmptyResult()
        assertIs<Result.Success<Unit>>(empty)
    }
}
