// AgentOrchestrationService.java
package br.com.edutech.modules.agent;

import org.springframework.stereotype.Service;

@Service
public class AgentOrchestrationService {

    private final RagAgent        ragAgent;
    private final StudyAgent      studyAgent;
    private final ContentAgent    contentAgent;
    private final EvaluationAgent evaluationAgent;

    public AgentOrchestrationService(RagAgent ragAgent,
                                     StudyAgent studyAgent,
                                     ContentAgent contentAgent,
                                     EvaluationAgent evaluationAgent) {
        this.ragAgent        = ragAgent;
        this.studyAgent      = studyAgent;
        this.contentAgent    = contentAgent;
        this.evaluationAgent = evaluationAgent;
    }

    public String route(String userId, String input) {
        return switch (detectIntent(input)) {
            case "study_plan" -> studyAgent.suggestNextContent(userId);
            case "generate"   -> contentAgent.generateFromInput(input);
            case "evaluate"   -> evaluationAgent.analyzePerformance(userId);
            default           -> ragAgent.searchKnowledge(input);
        };
    }

    public String studyPlan(String userId, String examDate, String examFocus) {
        return studyAgent.generateStudyPlan(userId, examDate, examFocus);
    }

    public String evaluate(String userId) {
        return evaluationAgent.analyzePerformance(userId);
    }

    public String generateContent(String input) {
        return contentAgent.generateFromInput(input);
    }

    private String detectIntent(String input) {
        String lower = input.toLowerCase();
        if (lower.contains("plano") || lower.contains("estudar") || lower.contains("trilha"))
            return "study_plan";
        if (lower.contains("gera") || lower.contains("criar") || lower.contains("flashcard"))
            return "generate";
        if (lower.contains("desempenho") || lower.contains("nota") || lower.contains("acerto"))
            return "evaluate";
        return "rag_query";
    }
}