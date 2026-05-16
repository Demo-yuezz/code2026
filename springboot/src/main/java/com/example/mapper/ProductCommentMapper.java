package com.example.mapper;

import com.example.entity.ProductComment;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface ProductCommentMapper {

    int insert(ProductComment comment);
    int deleteById(Integer id);
    int updateById(ProductComment comment);
    ProductComment selectById(Integer id);
    List<ProductComment> selectAll(ProductComment comment);
    List<ProductComment> selectAllByGoodsId(Integer goodsId);
    List<ProductComment> selectByGoodsId(Integer goodsId);
    List<ProductComment> selectReplies(Integer parentId);
    int addLike(Integer id);
    int reduceLike(Integer id);
    List<ProductComment> selectByUserId(Integer userId);
}
