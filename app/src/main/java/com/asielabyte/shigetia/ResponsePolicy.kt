package com.asielabyte.shigetia

import java.util.Locale

/** Keeps normal answers short while allowing more room for procedures and complete code. */
internal object ResponsePolicy {
    const val QUICK_RESPONSE_TOKENS = 128
    const val PROCEDURE_RESPONSE_TOKENS = 256
    const val CODE_RESPONSE_TOKENS = 512

    fun tokenLimit(question: String): Int {
        val text = question.lowercase(Locale.ROOT)
        val asksForCode = listOf(
            "código completo", "codigo completo", "script", "programa", "genera", "crea", "escribe",
            "implementa", "corrige", "modifica", "archivo completo", "función", "funcion"
        ).any(text::contains)
        if (asksForCode) return CODE_RESPONSE_TOKENS

        val asksForSteps = listOf(
            "cómo", "como", "pasos", "instala", "instalar", "configura", "configurar",
            "ejecutar", "comando", "copiar", "soluciona", "diagnostica"
        ).any(text::contains)
        return if (asksForSteps) PROCEDURE_RESPONSE_TOKENS else QUICK_RESPONSE_TOKENS
    }
}
