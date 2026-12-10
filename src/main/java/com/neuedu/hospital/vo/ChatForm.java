package com.neuedu.hospital.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * AI对话请求
 */
@Data
public class ChatForm {
    /**
     * 前端生成的会话id（比如uuid)，用于区分同一个用户的多个对话
     */
    @NotBlank(message = "会话id不能为空")
    @Size(max = 64,message = "会话 id 最多 64 个字符")
    private String sessionId;
    /**
     * 用户这次说的话
     */
    @NotBlank(message = "问题不能为空")
    @Size(max = 1000,message = "问题最多 1000 个字符")
    private String message;
}
