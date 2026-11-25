package com.fruitsales.service;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.ProductQuestion;

public interface ProductQuestionService {

    PageResult<ProductQuestion> listByProductId(Integer productId, int pageNum, int pageSize);

    void ask(ProductQuestion question);

    void reply(Integer id, String replyContent, Integer replyUserId);
}
