package com.br.intellecti.util;

import java.text.Normalizer;
import java.util.Locale;

/** Compara respostas ignorando maiúsculas, acentos, espaços extras e pontuação final. */
public final class AnswerMatcher {

    private AnswerMatcher() {
    }

    public static boolean matches(String given, String expected) {
        if (given == null || expected == null) {
            return false;
        }
        return normalize(given).equals(normalize(expected));
    }

    public static String normalize(String value) {
        String noAccents = Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return noAccents.toLowerCase(Locale.ROOT)
                .trim()
                .replaceAll("[.!?;,]+$", "")
                .replaceAll("\\s+", " ")
                .trim();
    }
}
