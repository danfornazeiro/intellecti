package com.br.intellecti.models.enums;

public enum QuestionType {
    /** Alternativas; a resposta correta é o texto de uma das opções. */
    MULTIPLE_CHOICE,
    /** Verdadeiro ou falso; a resposta correta é "true" ou "false". */
    TRUE_FALSE,
    /** Resposta curta digitada, comparada de forma tolerante. */
    SHORT_ANSWER
}
