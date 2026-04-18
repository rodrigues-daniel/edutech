package br.com.edutech.modules.agent;

import br.com.edutech.domain.UserProgress;
import br.com.edutech.modules.question.service.StatisticsService;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;
import dev.langchain4j.model.chat.ChatModel;

import java.util.List;
import java.util.stream.Collectors;

// EvaluationAgent.java
@Component
public class EvaluationAgent {

    private final StatisticsService statisticsService;
    private final ChatModel chatModel;

    public EvaluationAgent(StatisticsService statisticsService,
                           ChatModel chatModel) {
        this.statisticsService = statisticsService;
        this.chatModel = chatModel;
    }

    @Tool("Analisa desempenho e identifica pontos fracos do usuário")
    public String analyzePerformance(String userId) {
        List<UserProgress> progress = statisticsService.getProgress(userId);
        String data = progress.stream()
            .map(p -> "Disciplina: %s | Acertos: %d/%d | Taxa: %.1f%%"
                .formatted(p.subject(), p.correctAnswers(), p.totalQuestions(), p.accuracy() * 100))
            .collect(Collectors.joining("\n"));

        String prompt = """
            Analise este desempenho de estudante para concurso:
            %s
            
            Identifique:
            1. Disciplinas críticas que precisam de atenção
            2. Padrões de erro
            3. Sugestões específicas de melhoria
            """.formatted(data);
        return chatModel.chat(prompt);
    }
}