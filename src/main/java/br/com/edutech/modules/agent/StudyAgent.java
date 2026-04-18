package br.com.edutech.modules.agent;

import br.com.edutech.domain.UserProgress;
import br.com.edutech.modules.question.service.StatisticsService;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;
import dev.langchain4j.model.chat.ChatModel;

import java.util.List;
import java.util.stream.Collectors;

// StudyAgent.java
@Component
public class StudyAgent {

    private final StatisticsService statisticsService;
    private final ChatModel chatModel;

    public StudyAgent(StatisticsService statisticsService,
                      ChatModel chatModel) {
        this.statisticsService = statisticsService;
        this.chatModel = chatModel;
    }

    @Tool("Sugere próximo conteúdo de estudo baseado no desempenho do usuário")
    public String suggestNextContent(String userId) {
        List<UserProgress> progress = statisticsService.getProgress(userId);
        String summary = progress.stream()
                .map(p -> "%s: %.0f%% de acerto".formatted(p.subject(), p.accuracy() * 100))
                .collect(Collectors.joining(", "));

        return chatModel.chat("""
            Com base neste desempenho: %s
            Sugira 3 disciplinas/temas prioritários para estudo hoje.
            Priorize os temas com menor taxa de acerto. Seja direto e objetivo.
            """.formatted(summary));
    }

    @Tool("Gera trilha de estudos personalizada para uma data de prova")
    public String generateStudyPlan(String userId, String examDate, String examFocus) {
        return chatModel.chat("""
            Crie um plano de estudos personalizado.
            Data da prova: %s | Foco: %s
            Distribua os temas por dias considerando revisões espaçadas.
            Formato: JSON com array de dias contendo tema e duração em minutos.
            """.formatted(examDate, examFocus));
    }
}