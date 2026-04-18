package br.com.edutech.modules.memory.service;

import dev.langchain4j.model.chat.ChatModel;         // ← correto
import org.springframework.stereotype.Service;

@Service
public class MnemonicService {

    private final ChatModel chatModel;                // ← correto

    public MnemonicService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public String generateAcronym(String content) {
        return chatModel.chat("""
            Crie um acrônimo mnemônico em português para memorizar:
            %s
            Responda apenas com o acrônimo e sua decodificação.
            """.formatted(content));
    }

    public String generateStory(String keywords) {
        return chatModel.chat("""
            Crie uma história mental curta e memorável conectando estas palavras:
            %s
            A história deve ser vívida, estranha e fácil de visualizar. Máximo 5 frases.
            """.formatted(keywords));
    }

    public String generateVisualAssociation(String concept) {
        return chatModel.chat("""
            Crie uma associação visual forte para memorizar:
            %s
            Descreva uma imagem mental absurda e marcante que represente o conceito.
            """.formatted(concept));
    }
}