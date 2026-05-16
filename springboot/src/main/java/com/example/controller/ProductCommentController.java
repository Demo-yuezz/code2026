package com.example.controller;

import com.example.common.Result;
import com.example.entity.ProductComment;
import com.example.service.ProductCommentService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/productComment")
public class ProductCommentController {

    @Resource
    private ProductCommentService productCommentService;

    @PostMapping("/add")
    public Result add(@RequestBody ProductComment comment) {
        productCommentService.add(comment);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        productCommentService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody ProductComment comment) {
        productCommentService.updateById(comment);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        ProductComment comment = productCommentService.selectById(id);
        return Result.success(comment);
    }

    @GetMapping("/selectAll")
    public Result selectAll(ProductComment comment) {
        List<ProductComment> list = productCommentService.selectAll(comment);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(ProductComment comment,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<ProductComment> page = productCommentService.selectPage(comment, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/goods/{goodsId}")
    public Result selectByGoodsId(@PathVariable Integer goodsId) {
        List<ProductComment> list = productCommentService.selectByGoodsId(goodsId);
        return Result.success(list);
    }

    @PostMapping("/like/{id}")
    public Result addLike(@PathVariable Integer id) {
        productCommentService.addLike(id);
        return Result.success();
    }

    @PostMapping("/unlike/{id}")
    public Result reduceLike(@PathVariable Integer id) {
        productCommentService.reduceLike(id);
        return Result.success();
    }

    @GetMapping("/myComments")
    public Result selectMyComments(@RequestParam Integer userId) {
        List<ProductComment> list = productCommentService.selectByUserId(userId);
        return Result.success(list);
    }
}
