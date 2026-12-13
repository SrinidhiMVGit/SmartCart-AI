package com.srinidhi.smartcart.ai.service;

import com.srinidhi.smartcart.ai.model.ParsedQueryIntent;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QueryUnderstandingService {
    private ChatClient chatClient;

    public QueryUnderstandingService(ChatClient.Builder builder) {
        this.chatClient = builder.defaultSystem("""
                You're an e-commerce search query understanding engine.
                Rewrite messy customer queries into clean search intent, expand synonyms
                extract dietary/product exclusions, and detect any price ceiling.
                Use the provided session history and user affinity for disambiguation.
                """)
                .build();
    }

    public ParsedQueryIntent understandQuery(String sanitizeQuery, List<String> sessionHistory, String userAffinity) {
        try {
            return chatClient.prompt()
                    .user(u -> u.text("""
                            UserAffinity: {affinity}
                            Recent Session Queries: {history}
                            Current Query: {query}
                            """)
                            .param("affinity", userAffinity)
                            .param("history", String.join("->", sessionHistory))
                            .param("query", sanitizeQuery))
                    .call()
                    .entity(ParsedQueryIntent.class);
        }
        catch (Exception ex) {
            //graceful degradation if LLM API times out or rate limits
            return new ParsedQueryIntent("FALLBACK_KEYWORD", sanitizeQuery, List.of(), List.of(), null);
        }
    }
}
