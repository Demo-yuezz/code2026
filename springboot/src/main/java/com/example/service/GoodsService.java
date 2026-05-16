package com.example.service;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Account;
import com.example.entity.Goods;
import com.example.exception.CustomException;
import com.example.mapper.CartMapper;
import com.example.mapper.GoodsMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 业务处理
 **/
@Service
public class GoodsService {

    @Resource
    private GoodsMapper goodsMapper;
    @Resource
    CartMapper cartMapper;

    /**
     * 新增
     */
    public void add(Goods goods) {
        if (goods.getPrice() == null || goods.getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new CustomException("商品价格必须大于0");
        }
        goods.setViews(0);
        goods.setSaleCount(0);
        String now = DateUtil.now();
        goods.setTime(now);
        goodsMapper.insert(goods);
    }

    /**
     * 删除
     */
    @Transactional
    public void deleteById(Integer id) {
        goodsMapper.deleteById(id);
        // 删除购物车的对应的商品
        cartMapper.deleteByGoodsId(id);
    }

    /**
     * 修改
     */
    public void updateById(Goods goods) {
        if (goods.getPrice() != null && goods.getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new CustomException("商品价格必须大于0");
        }
        goodsMapper.updateById(goods);
        if ("下架".equals(goods.getStatus())) {
            cartMapper.deleteByGoodsId(goods.getId());
        }
    }
    /**
     * 根据ID查询
     */
    public Goods selectById(Integer id) {
        return goodsMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Goods> selectAll(Goods goods) {
        return goodsMapper.selectAll(goods);
    }

    /**
     * 分页查询
     */
    public PageInfo<Goods> selectPage(Goods goods, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Goods> list = goodsMapper.selectAll(goods);
        return PageInfo.of(list);
    }

    /**
     * 查询热销商品
     */
    public List<Goods> selectHotGoods() {
        return goodsMapper.selectHotGoods();
    }

    /**
     * 查询滞销商品
     */
    public List<Goods> selectColdGoods() {
        return goodsMapper.selectColdGoods();
    }

    /**
     * 查询库存不足的商品
     */
    public List<Goods> selectLowStock() {
        return goodsMapper.selectLowStock();
    }


}