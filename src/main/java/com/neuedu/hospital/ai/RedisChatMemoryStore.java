package com.neuedu.hospital.ai;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 把聊天记录存到 Redis。
 *
 * <p>不实现这个接口的话，会话记忆默认存在 JVM 内存里，应用一重启就全丢了。
 * 存 Redis 后重启也能接着聊。</p>
 *
 * <p>注意注入的是我们自己配的 wyRedisTemplate（JSON 序列化），
 * 不是 Boot 默认那个 JDK 序列化的。</p>
 */
@Component
public class RedisChatMemoryStore implements ChatMemoryStore {
    @Resource(name = "wyRedisTemplate")
    private RedisTemplate<String,Object> redisTemplate;

    /** 统一加前缀，方便 redis-cli 查看和清理 */
    private String key(Object memoryId){
        return "ai:chat:memory:" + memoryId;
    }
    @Override
    public List<ChatMessage> getMessages(Object memoryId){
        Object value = redisTemplate.opsForValue().get(key(memoryId));
        if (value == null){
            return List.of();
        }
        // LangChain4j 自带的序列化：把 JSON 还原成 ChatMessage 列表
        return ChatMessageDeserializer.messagesFromJson(value.toString());
    }
    @Override
    public void updateMessages(Object memoryId,List<ChatMessage> messages){
        redisTemplate.opsForValue().set(key(memoryId), ChatMessageSerializer.messagesToJson(messages));
    }

    @Override
    public void deleteMessages(Object memoryId){
        redisTemplate.delete(key(memoryId));
    }
}
