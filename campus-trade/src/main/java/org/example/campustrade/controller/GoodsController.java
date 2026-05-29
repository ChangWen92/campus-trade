package org.example.campustrade.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.jsonwebtoken.Claims;
import org.example.campustrade.common.Result;
import org.example.campustrade.entity.Goods;
import org.example.campustrade.exception.BusinessException;
import org.example.campustrade.service.GoodsService;
import org.example.campustrade.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;
/**
 * ClassName: GoodsController
 *
 * @Author 高宇
 * @Create 2026/5/22 16:42
 * @Version 1.0
 */



@RestController
@RequestMapping("/goods")
public class GoodsController {

    @Autowired
    private GoodsService goodsService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @PostMapping("/publish")
    public Result publish(@RequestBody Goods goods, @RequestHeader("Authorization") String token) {
        String realToken = token.replace("Bearer ", "");
        Claims claims = JwtUtil.parseToken(realToken);
        Long userId = Long.valueOf(claims.getSubject());

        if (goods.getTitle() == null || goods.getPrice() == null) {
            throw new BusinessException("标题和价格不能为空");
        }

        goods.setUserId(userId);
        goods.setStatus(1);
        goods.setStock(goods.getStock() == null ? 1 : goods.getStock());
        goods.setViewCount(0);

        goodsService.save(goods);

        redisTemplate.delete(redisTemplate.keys("goods:search:*"));

        return Result.success("发布成功");
    }

    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestParam(required = false) Integer categoryId,
                       @RequestParam(required = false) String keyword) {
        QueryWrapper<Goods> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1).eq("deleted", 0).orderByDesc("create_time");

        if (categoryId != null) {
            wrapper.eq("category_id", categoryId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like("title", keyword);
        }

        Page<Goods> pageResult = goodsService.page(new Page<>(page, size), wrapper);
        return Result.success(pageResult);
    }

    @GetMapping("/detail/{id}")
    public Result detail(@PathVariable Long id) {
        Goods goods = goodsService.getById(id);
        if (goods == null || goods.getDeleted() == 1 || goods.getStatus() == 0) {
            throw new BusinessException("商品不存在或已下架");
        }
        goods.setViewCount(goods.getViewCount() + 1);
        goodsService.updateById(goods);
        return Result.success(goods);
    }

    @GetMapping("/my")
    public Result myGoods(@RequestHeader("Authorization") String token,
                          @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size) {
        String realToken = token.replace("Bearer ", "");
        Claims claims = JwtUtil.parseToken(realToken);
        Long userId = Long.valueOf(claims.getSubject());

        QueryWrapper<Goods> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("deleted", 0).orderByDesc("create_time");

        Page<Goods> pageResult = goodsService.page(new Page<>(page, size), wrapper);
        return Result.success(pageResult);
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        String realToken = token.replace("Bearer ", "");
        Claims claims = JwtUtil.parseToken(realToken);
        Long userId = Long.valueOf(claims.getSubject());

        Goods goods = goodsService.getById(id);
        if (goods == null || goods.getDeleted() == 1) {
            throw new BusinessException("商品不存在");
        }
        if (!goods.getUserId().equals(userId)) {
            throw new BusinessException("无权删除他人商品");
        }

        goodsService.removeById(id);

        redisTemplate.delete(redisTemplate.keys("goods:search:*"));

        return Result.success("删除成功");
    }

    @PutMapping("/update")
    public Result update(@RequestBody Goods goods, @RequestHeader("Authorization") String token) {
        String realToken = token.replace("Bearer ", "");
        Claims claims = JwtUtil.parseToken(realToken);
        Long userId = Long.valueOf(claims.getSubject());

        if (goods.getId() == null) {
            throw new BusinessException("商品ID不能为空");
        }

        Goods exist = goodsService.getById(goods.getId());
        if (exist == null || exist.getDeleted() == 1) {
            throw new BusinessException("商品不存在");
        }
        if (!exist.getUserId().equals(userId)) {
            throw new BusinessException("无权修改他人商品");
        }

        goods.setUserId(null);
        goods.setStatus(null);
        goods.setViewCount(null);
        goods.setDeleted(null);
        goods.setCreateTime(null);

        goodsService.updateById(goods);

        redisTemplate.delete(redisTemplate.keys("goods:search:*"));

        return Result.success("修改成功");
    }

    @GetMapping("/search")
    public Result search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        String cacheKey = "goods:search:" + page + ":" + size + ":"
                + (keyword == null ? "" : keyword) + ":"
                + (categoryId == null ? "" : categoryId);

        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            Page<Goods> result = JSON.parseObject(cached, new TypeReference<Page<Goods>>() {});
            return Result.success(result);
        }

        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getDeleted, 0)
                .eq(Goods::getStatus, 1)
                .orderByDesc(Goods::getCreateTime);

        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(Goods::getTitle, keyword.trim());
        }
        if (categoryId != null) {
            wrapper.eq(Goods::getCategoryId, categoryId);
        }

        Page<Goods> result = goodsService.page(new Page<>(page, size), wrapper);

        redisTemplate.opsForValue().set(cacheKey, JSON.toJSONString(result), 5, TimeUnit.MINUTES);

        return Result.success(result);
    }
}