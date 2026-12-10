package com.neuedu.hospital.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;

/**
        * AI 助手接口。
        *
        * <p>不用写实现类：AiServices 会在运行时用动态代理生成实现。
        * 方法签名就是"调用一次对话"。</p>
        *
        * <p>@MemoryId：给框架一个会话标识，同一个 id 的对话会共享上下文；
        * @UserMessage：告诉框架哪个参数是用户这次说的话。</p>
        */
public interface ChatAssistant {
    String chat(@MemoryId String memoryId, @UserMessage String message);
}
