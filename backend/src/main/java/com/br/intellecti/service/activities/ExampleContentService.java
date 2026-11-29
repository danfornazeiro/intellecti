package com.br.intellecti.service.activities;

import com.br.intellecti.dto.activities.ActivityDTO;
import com.br.intellecti.dto.activities.ActivityRequestDTO;
import com.br.intellecti.dto.activities.QuestionRequestDTO;
import com.br.intellecti.dto.activities.TopicDTO;
import com.br.intellecti.dto.activities.TopicRequestDTO;
import com.br.intellecti.models.enums.ActivityAudience;
import com.br.intellecti.models.enums.ActivityCategory;
import com.br.intellecti.models.enums.ActivityStatus;
import com.br.intellecti.models.enums.ActivityType;
import com.br.intellecti.models.enums.QuestionType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Cria pastas de exemplo para o professor começar: "Present Perfect" (Gramática) e
 * "Wild Animals" (Vocabulário, kids). Os links apontam para buscas reais no YouTube/Wordwall
 * e devem ser trocados pelo material do professor.
 */
@Service
public class ExampleContentService {

    private final ActivityLibraryService library;
    private final ActivityQuestionService questions;
    private final Clock clock;

    public ExampleContentService(ActivityLibraryService library, ActivityQuestionService questions, Clock clock) {
        this.library = library;
        this.questions = questions;
        this.clock = clock;
    }

    @Transactional
    public List<TopicDTO> createExamples(String username) {
        Set<String> existing = library.listTopics(username, null).stream()
                .map(t -> t.title().toLowerCase())
                .collect(Collectors.toSet());
        List<TopicDTO> created = new ArrayList<>();
        if (!existing.contains("present perfect")) {
            created.add(presentPerfect(username));
        }
        if (!existing.contains("wild animals")) {
            created.add(wildAnimals(username));
        }
        return created;
    }

    private TopicDTO presentPerfect(String username) {
        TopicDTO topic = library.createTopic(new TopicRequestDTO(ActivityCategory.GRAMMAR, "Present Perfect",
                "Have/has + particípio passado para experiências e ações que se conectam ao presente.",
                ActivityAudience.TEENS), username);
        LocalDate today = LocalDate.now(clock);

        activity(topic, ActivityType.EXPLANATION, "O que é o Present Perfect", "Leia a explicação com atenção.", """
                Estrutura: sujeito + have/has + verbo no particípio passado.
                • I have visited London.  • She has finished her homework.
                Use para experiências de vida (ever/never), ações recentes (just/already/yet)
                e situações que começaram no passado e continuam (for/since).""", null, 5, null, null, false, username);
        activity(topic, ActivityType.VIDEO, "Vídeo curto: Present Perfect", "Assista e anote três exemplos.", null,
                "https://www.youtube.com/results?search_query=present+perfect+tense+explained", 5, null, null, false, username);
        activity(topic, ActivityType.WRITING_EXERCISE, "Present Perfect Exercise",
                "Escreva 5 frases sobre coisas que você já fez ou nunca fez.",
                "Use ever, never, already, just e yet pelo menos uma vez cada.", null, 20, null, null, false, username);
        activity(topic, ActivityType.WORDWALL_GAME, "Jogo: Present Perfect", "Jogue e depois marque como concluído.", null,
                "https://wordwall.net/pt/community/present-perfect", 10, null, null, false, username);
        activity(topic, ActivityType.NOTEBOOK_EXERCISE, "Exercício no caderno",
                "Faça no caderno e envie uma foto.",
                "Complete com have ou has: 1) I ___ eaten sushi. 2) He ___ lost his keys. 3) We ___ never been to Rio.",
                null, 10, null, null, false, username);

        ActivityDTO quiz = activity(topic, ActivityType.QUIZ, "Quiz semanal: Present Perfect",
                "Revisão da semana valendo pontos.", null, null, 0, today, today.plusDays(6), true, username);
        question(quiz, "She ___ (finish) her homework.", QuestionType.MULTIPLE_CHOICE,
                List.of("has finished", "have finished", "finished"), "has finished", "Com she/he/it usamos has.", 4, username);
        question(quiz, "\"I have went\" está correto.", QuestionType.TRUE_FALSE, List.of(), "false",
                "O particípio de go é gone: I have gone.", 3, username);
        question(quiz, "Qual é o particípio de \"eat\"?", QuestionType.SHORT_ANSWER, List.of(), "eaten",
                "eat – ate – eaten.", 3, username);

        ActivityDTO test = activity(topic, ActivityType.KNOWLEDGE_TEST, "Teste de conhecimento",
                "Você tem apenas uma tentativa.", null, null, 0, null, null, false, username);
        question(test, "Complete: They ___ lived here since 2010.", QuestionType.MULTIPLE_CHOICE,
                List.of("have", "has", "are"), "have", "They → have.", 5, username);
        question(test, "Usamos \"for\" com um período de tempo (for two years).", QuestionType.TRUE_FALSE, List.of(),
                "true", "for + período; since + ponto de início.", 5, username);
        return library.getTopic(topic.id(), username);
    }

    private TopicDTO wildAnimals(String username) {
        TopicDTO topic = library.createTopic(new TopicRequestDTO(ActivityCategory.VOCABULARY, "Wild Animals",
                "Vocabulário de animais selvagens para crianças.", ActivityAudience.KIDS), username);
        activity(topic, ActivityType.EXPLANATION, "Wild animals", "Leia os nomes em voz alta.",
                "lion (leão) • tiger (tigre) • elephant (elefante) • giraffe (girafa) • zebra • monkey (macaco) • snake (cobra)",
                null, 5, null, null, false, username);
        activity(topic, ActivityType.WORDWALL_GAME, "Wild animals - wordsearch (kids)", "Encontre os animais no caça-palavras.",
                null, "https://wordwall.net/pt/community/wild-animals-wordsearch", 10, null, null, false, username);
        ActivityDTO quiz = activity(topic, ActivityType.QUIZ, "Quiz: Wild animals", "Escolha a resposta certa.",
                null, null, 0, null, null, false, username);
        question(quiz, "Como se diz \"girafa\" em inglês?", QuestionType.MULTIPLE_CHOICE,
                List.of("giraffe", "zebra", "lion"), "giraffe", null, 2, username);
        question(quiz, "\"Snake\" significa cobra.", QuestionType.TRUE_FALSE, List.of(), "true", null, 2, username);
        return library.getTopic(topic.id(), username);
    }

    private ActivityDTO activity(TopicDTO topic, ActivityType type, String title, String instructions, String content,
                                 String url, int points, LocalDate start, LocalDate due, boolean weekly, String username) {
        return library.createActivity(topic.id(), new ActivityRequestDTO(type, title, instructions, content, url, points,
                start, due, weekly, ActivityStatus.PUBLISHED, null), username);
    }

    private void question(ActivityDTO activity, String statement, QuestionType type, List<String> options,
                          String correct, String explanation, int points, String username) {
        questions.addQuestion(activity.id(), new QuestionRequestDTO(statement, type, options, correct, explanation,
                points, null), username);
    }
}
