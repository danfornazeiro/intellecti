package com.br.intellecti.models.enums;

/** Tipos de material dentro de cada pasta de tema. */
public enum ActivityType {
    /** Explicação do tema (texto + anexos). */
    EXPLANATION(false),
    /** Vídeo curto (link do YouTube/Vimeo ou arquivo). */
    VIDEO(false),
    /** Exercício online: o aluno escreve a resposta na plataforma. */
    WRITING_EXERCISE(true),
    /** Jogo do Wordwall (link de acesso). */
    WORDWALL_GAME(false),
    /** Exercício para fazer no caderno: o aluno envia foto/arquivo. */
    NOTEBOOK_EXERCISE(true),
    /** Quiz com questões objetivas (correção automática). */
    QUIZ(false),
    /** Teste de conhecimento (correção automática). */
    KNOWLEDGE_TEST(false);

    private final boolean manualGrading;

    ActivityType(boolean manualGrading) {
        this.manualGrading = manualGrading;
    }

    /** Tipos em que o professor corrige a entrega manualmente. */
    public boolean isManualGrading() {
        return manualGrading;
    }

    /** Tipos corrigidos automaticamente a partir das questões. */
    public boolean hasQuestions() {
        return this == QUIZ || this == KNOWLEDGE_TEST;
    }
}
