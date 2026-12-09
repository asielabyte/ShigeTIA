package com.asielabyte.shigetia

import org.junit.Assert.assertEquals
import org.junit.Test

class ResponsePolicyTest {
    @Test
    fun simpleQuestionsUseTheShortLimit() {
        assertEquals(128, ResponsePolicy.tokenLimit("¿Qué es un modelo local?"))
    }

    @Test
    fun proceduralQuestionsGetMoreRoom() {
        assertEquals(256, ResponsePolicy.tokenLimit("¿Cómo cargo un modelo GGUF?"))
    }

    @Test
    fun codeRequestsGetTheLargestLimit() {
        assertEquals(512, ResponsePolicy.tokenLimit("Escribe el código completo de ejemplo"))
    }
}
