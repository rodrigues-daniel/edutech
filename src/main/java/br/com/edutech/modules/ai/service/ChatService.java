package br.com.edutech.modules.ai.service;

import br.com.edutech.domain.ChatMessage;
import br.com.edutech.modules.ai.repository.AiHistoryRepository;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class ChatService {

    private final ChatModel          chatModel;
    private final StreamingChatModel streamingModel;
    private final AiHistoryRepository historyRepository;

    public ChatService(ChatModel chatModel,
                       StreamingChatModel streamingModel,
                       AiHistoryRepository historyRepository) {
        this.chatModel         = chatModel;
        this.streamingModel    = streamingModel;
        this.historyRepository = historyRepository;
    }

    public String chat(String sessionId, String userInput) {
        List<ChatMessage> history = historyRepository.findBySession(sessionId);

        List<dev.langchain4j.data.message.ChatMessage> messages = new ArrayList<>();
        messages.add(SystemMessage.from(
            "Você é um tutor especializado em concursos públicos. " +
            "Responda de forma didática, objetiva e em português."
        ));

        for (ChatMessage msg : history) {
            if ("user".equals(msg.role())) {
                messages.add(UserMessage.from(msg.content()));
            } else {
                messages.add(dev.langchain4j.data.message.AiMessage.from(msg.content()));
            }
        }
        messages.add(UserMessage.from(userInput));

        ChatResponse response = chatModel.chat(messages);
        String reply = response.aiMessage().text();

        historyRepository.save(new ChatMessage(null, sessionId, "user",      userInput, Instant.now()));
        historyRepository.save(new ChatMessage(null, sessionId, "assistant", reply,     Instant.now()));
        return reply;
    }

    public SseEmitter streamChat(String sessionId, String userInput) {
        SseEmitter emitter     = new SseEmitter(120_000L);
        StringBuilder fullReply = new StringBuilder();

        streamingModel.chat(
            List.of(UserMessage.from(userInput)),
            new StreamingChatResponseHandler() {

                @Override
                public void onPartialResponse(String token) {
                    try {
                        emitter.send(SseEmitter.event().data(token));
                        fullReply.append(token);
                    } catch (IOException e) {
                        emitter.completeWithError(e);
                    }
                }

                @Override
                public void onCompleteResponse(ChatResponse response) {
                    try {
                        emitter.send(SseEmitter.event().data("[DONE]"));
                        historyRepository.save(new ChatMessage(null, sessionId, "user",      userInput,            Instant.now()));
                        historyRepository.save(new ChatMessage(null, sessionId, "assistant", fullReply.toString(), Instant.now()));
                        emitter.complete();
                    } catch (IOException e) {
                        emitter.completeWithError(e);
                    }
                }

                @Override
                public void onError(Throwable error) {
                    emitter.completeWithError(error);
                }
            }
        );
        return emitter;
    }
}