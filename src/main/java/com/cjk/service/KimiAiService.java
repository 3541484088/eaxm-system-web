package com.cjk.service;


import com.cjk.vo.AiGenerateRequestVo;
import com.cjk.vo.QuestionImportVo;

import java.util.List;

/**
 * Kimi AI服务接口
 * 用于调用Kimi API生成题目
 */
public interface KimiAiService {
    String buildPrompt(AiGenerateRequestVo request);

    String callKimiAI(String prompt) throws InterruptedException;
}