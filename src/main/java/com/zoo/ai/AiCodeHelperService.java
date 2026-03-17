package com.zoo.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;
import reactor.core.publisher.Flux;

import java.util.List;


public interface AiCodeHelperService {

    // 流式对话
    @SystemMessage(fromResource = "prompts/animal-popular-science-prompt.txt")
    Flux<String> chatWithAnimal(@UserMessage String animal);

    // RAG+Memory
    @SystemMessage(fromResource = "prompts/chat-with-ai.txt")
    String chatWithAI(@MemoryId int memoryId, @UserMessage String userMessage);
}
