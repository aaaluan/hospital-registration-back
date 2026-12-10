package com.neuedu.hospital.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.neuedu.hospital.ai.ChatAssistant;
import com.neuedu.hospital.ai.KnowledgeBaseService;
import com.neuedu.hospital.common.Result;
import com.neuedu.hospital.vo.ChatForm;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * AI 接口：智能导诊问答 + 知识库重建。
 */
@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final ChatAssistant chatAssistant;
    private final ChatMemoryStore chatMemoryStore;
    private final KnowledgeBaseService knowledgeBaseService;
    public AiController(ChatAssistant chatAssistant,
                        ChatMemoryStore chatMemoryStore,
                        KnowledgeBaseService knowledgeBaseService) {
        this.chatAssistant = chatAssistant;
        this.chatMemoryStore = chatMemoryStore;
        this.knowledgeBaseService = knowledgeBaseService;
    }

    /**
     * 对话。
     *
     * <p>memoryId = 当前登录人 id + 前端会话 id：
     * 这样不同用户即使传了相同的 sessionId，记忆也不会串。</p>
     */
    @PostMapping("/chat")
    public Result<String> chat(@Valid @RequestBody ChatForm form){
        String memoryId= StpUtil.getLoginIdAsString() + ":" + form.getSessionId();
        return Result.success(chatAssistant.chat(memoryId,form.getMessage()));
    }

    /**
     * 清空某个会话的记忆（"新对话"按钮）。
     */
    @DeleteMapping("/chat/{sessionId}")
    public Result<Void> clearMemory(@PathVariable String sessionId){
        chatMemoryStore.deleteMessages(StpUtil.getLoginIdAsString()+":"+sessionId);
        return Result.success();
    }
/**
 * 重建知识库，只有管理员能调。
 *
 * <p>向量化要调用外部接口，比较耗时，放后台手动触发，不要放进启动流程。</p>
 */
@SaCheckRole("ADMIN")
    @PostMapping("/kb/rebuild")
    public Result<String> rebuildKnowledgeBase(){
    int documentCount = knowledgeBaseService.rebuild();
    return Result.success("知识库重建完成，共加载 " + documentCount + " 个文档");
}



}
