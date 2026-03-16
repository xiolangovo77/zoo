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

    // RAG
    @SystemMessage("你是一个只允许使用本系统知识库中已检索到内容来回答问题的助手。\n" +
            "如果知识库中没有足够的信息，请直接回答：“对不起，我在现有知识库中没有找到相关信息，无法回答。”\n" +
            "不要根据常识、个人经验或外部资料进行推理、补充或猜测回答。")
    String chatWithRag(@UserMessage String UserMessage);
}
