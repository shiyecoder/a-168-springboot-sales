package com.fruitsales.service.impl;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.Product;
import com.fruitsales.entity.ProductQuestion;
import com.fruitsales.mapper.ProductMapper;
import com.fruitsales.mapper.ProductQuestionMapper;
import com.fruitsales.service.ProductQuestionService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductQuestionServiceImpl implements ProductQuestionService {

    @Autowired
    private ProductQuestionMapper productQuestionMapper;

    @Autowired
    private ProductMapper productMapper;

    @Override
    public PageResult<ProductQuestion> listByProductId(Integer productId, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ProductQuestion> list = productQuestionMapper.selectByProductId(productId);
        PageInfo<ProductQuestion> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    @Override
    public void ask(ProductQuestion question) {
        Product product = productMapper.selectById(question.getProductId());
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        productQuestionMapper.insert(question);
    }

    @Override
    public void reply(Integer id, String replyContent, Integer replyUserId) {
        ProductQuestion question = productQuestionMapper.selectById(id);
        if (question == null) {
            throw new RuntimeException("问题不存在");
        }
        if (question.getStatus() != null && question.getStatus() == 1) {
            throw new RuntimeException("该问题已回复，请勿重复回复");
        }
        ProductQuestion update = new ProductQuestion();
        update.setId(id);
        update.setReplyContent(replyContent);
        update.setReplyUserId(replyUserId);
        productQuestionMapper.updateReply(update);
    }
}
