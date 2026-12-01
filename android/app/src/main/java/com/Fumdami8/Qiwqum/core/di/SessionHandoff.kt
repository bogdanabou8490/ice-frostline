package com.Fumdami8.Qiwqum.core.di

import com.Fumdami8.Qiwqum.domain.model.SessionResult

class SessionHandoff {

    private var lastResult: SessionResult? = null

    fun publish(result: SessionResult) {
        lastResult = result
    }

    fun read(sessionId: Long): SessionResult? =
        lastResult?.takeIf { it.sessionId == sessionId }
}
