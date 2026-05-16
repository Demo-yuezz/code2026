package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.ProductComment;
import com.example.entity.User;
import com.example.mapper.ProductCommentMapper;
import com.example.mapper.UserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProductCommentService {

    @Resource
    private ProductCommentMapper productCommentMapper;
    @Resource
    private UserMapper userMapper;

    public void add(ProductComment comment) {
        comment.setTime(DateUtil.now());
        if (comment.getUserId() != null) {
            User user = userMapper.selectById(comment.getUserId());
            if (user != null) {
                comment.setUserName(user.getName());
                comment.setUserAvatar(user.getAvatar());
            }
        }
        productCommentMapper.insert(comment);
    }

    public void deleteById(Integer id) {
        productCommentMapper.deleteById(id);
    }

    public void updateById(ProductComment comment) {
        productCommentMapper.updateById(comment);
    }

    public ProductComment selectById(Integer id) {
        return productCommentMapper.selectById(id);
    }

    public List<ProductComment> selectAll(ProductComment comment) {
        return productCommentMapper.selectAll(comment);
    }

    public PageInfo<ProductComment> selectPage(ProductComment comment, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ProductComment> list = productCommentMapper.selectAll(comment);
        return PageInfo.of(list);
    }

    public List<ProductComment> selectByGoodsId(Integer goodsId) {
        List<ProductComment> allComments = productCommentMapper.selectAllByGoodsId(goodsId);
        
        Map<Integer, List<ProductComment>> grouped = allComments.stream()
            .collect(Collectors.groupingBy(c -> c.getParentId() == null ? 0 : c.getParentId()));
        
        List<ProductComment> topLevelComments = grouped.getOrDefault(0, new ArrayList<>());
        
        for (ProductComment comment : topLevelComments) {
            List<ProductComment> children = grouped.get(comment.getId());
            if (children != null && !children.isEmpty()) {
                comment.setChildren(children);
            }
        }
        
        return topLevelComments;
    }

    public void addLike(Integer id) {
        productCommentMapper.addLike(id);
    }

    public void reduceLike(Integer id) {
        productCommentMapper.reduceLike(id);
    }

    public List<ProductComment> selectByUserId(Integer userId) {
        return productCommentMapper.selectByUserId(userId);
    }
}
