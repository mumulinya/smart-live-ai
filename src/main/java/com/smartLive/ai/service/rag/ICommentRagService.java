package com.smartLive.ai.service.rag;

import com.smartLive.ai.entity.vo.CommentVO;

import java.util.List;

public interface ICommentRagService {
    /**
     * 获取评论列表
     *
     * @param commentVO
     * @param userMessage
     * @return
     */
    List<CommentVO> getComments(CommentVO commentVO, String userMessage);
}
