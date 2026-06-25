package com.avinash.spring_ai_support_bot;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/support")
public class SupportChatController {

    private final ChatClient chatClient;

    public SupportChatController(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
        this.chatClient = chatClientBuilder
                .defaultSystem("You are a helpful customer support agent for Acme Store. " +
                        "You must strictly answer the user's questions based on the provided context. " +
                        "If the answer is not contained within the provided context, you must reply: " +
                        "'I am sorry, but I do not have information on that topic.' Do not use outside knowledge.")
                .defaultAdvisors(new QuestionAnswerAdvisor(vectorStore))
                .build();
    }

    @PostMapping("/chat")
    public String chat(@RequestBody Map<String, String> payload) {
        String question = payload.get("question");
        if (question == null || question.isBlank()) {
            return "Please provide a question.";
        }

        return this.chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}
