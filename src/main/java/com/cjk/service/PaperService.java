package com.cjk.service;

import com.cjk.entity.Paper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cjk.vo.AiPaperVo;
import com.cjk.vo.PaperVo;

/**
 * 试卷服务接口
 */
public interface PaperService extends IService<Paper> {

    Paper savePaper(PaperVo paperVo);

    Paper savePaperByAI(AiPaperVo aiPaperVo);

    Paper updatePaper(Integer id, PaperVo paperVo);

    void removePaperById(Integer id);

    Paper getPaperDetailById(Integer id);
}