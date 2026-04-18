package br.com.edutech.modules.agent;

import br.com.edutech.modules.ai.service.RagService;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

// RagAgent.java
@Component
public class RagAgent {

    private final RagService ragService;

    // O agente ADK é configurado com ferramentas que o modelo pode invocar
    // via function calling. Cada método @Tool vira uma ferramenta disponível.

    public RagAgent(RagService ragService) {
        this.ragService = ragService;
    }

    @Tool("Busca informações relevantes na base de conhecimento usando busca semântica")
    public String searchKnowledge(String query) {
        return ragService.query(query);
    }

    @Tool("Indexa novo conteúdo na base vetorial para uso futuro")
    public String ingestContent(String content, String referenceId, String type) {
        ragService.ingest(content, referenceId, type);
        return "Conteúdo indexado com sucesso: " + referenceId;
    }
}