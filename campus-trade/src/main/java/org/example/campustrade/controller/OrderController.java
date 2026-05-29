package org.example.campustrade.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.jsonwebtoken.Claims;
import org.example.campustrade.common.Result;
import org.example.campustrade.entity.Goods;
import org.example.campustrade.entity.Order;
import org.example.campustrade.service.GoodsService;
import org.example.campustrade.service.OrderService;
import org.example.campustrade.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * ClassName: OrderController
 *
 * @Author 高宇
 * @Create 2026/5/22 16:54
 * @Version 1.0
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private GoodsService goodsService;

    // 生成订单号
    private String generateOrderNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.valueOf(new Random().nextInt(9000) + 1000);
        return time + random;
    }

    // 创建订单
    @PostMapping("/create")
    public Result create(@RequestParam Long goodsId, @RequestHeader("Authorization") String token) {
        try {
            String realToken = token.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(realToken);
            Long buyerId = Long.valueOf(claims.getSubject());

            Goods goods = goodsService.getById(goodsId);
            if (goods == null || goods.getDeleted() == 1 || goods.getStatus() == 0) {
                return Result.error("商品不存在或已下架");
            }
            if (goods.getStock() <= 0) {
                return Result.error("商品库存不足");
            }
            if (goods.getUserId().equals(buyerId)) {
                return Result.error("不能购买自己的商品");
            }

            goods.setStock(goods.getStock() - 1);
            goodsService.updateById(goods);

            Order order = new Order();
            order.setOrderNo(generateOrderNo());
            order.setBuyerId(buyerId);
            order.setSellerId(goods.getUserId());
            order.setGoodsId(goodsId);
            order.setGoodsTitle(goods.getTitle());
            order.setGoodsImage(goods.getImages());
            order.setAmount(goods.getPrice());
            order.setStatus(0);

            orderService.save(order);
            return Result.success(order.getOrderNo());
        } catch (Exception e) {
            return Result.error("下单失败：" + e.getMessage());
        }
    }

    // 我的订单（买家）
    @GetMapping("/my")
    public Result myOrders(@RequestHeader("Authorization") String token,
                           @RequestParam(defaultValue = "1") Integer page,
                           @RequestParam(defaultValue = "10") Integer size) {
        try {
            String realToken = token.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(realToken);
            Long buyerId = Long.valueOf(claims.getSubject());

            QueryWrapper<Order> wrapper = new QueryWrapper<>();
            wrapper.eq("buyer_id", buyerId).eq("deleted", 0).orderByDesc("create_time");

            Page<Order> pageResult = orderService.page(new Page<>(page, size), wrapper);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error("token无效");
        }
    }

    // 我卖出的订单（卖家）
    @GetMapping("/sold")
    public Result soldOrders(@RequestHeader("Authorization") String token,
                             @RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer size) {
        try {
            String realToken = token.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(realToken);
            Long sellerId = Long.valueOf(claims.getSubject());

            QueryWrapper<Order> wrapper = new QueryWrapper<>();
            wrapper.eq("seller_id", sellerId).eq("deleted", 0).orderByDesc("create_time");

            Page<Order> pageResult = orderService.page(new Page<>(page, size), wrapper);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error("token无效");
        }
    }

    // 订单详情
    @GetMapping("/detail/{orderNo}")
    public Result detail(@PathVariable String orderNo, @RequestHeader("Authorization") String token) {
        try {
            String realToken = token.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(realToken);
            Long userId = Long.valueOf(claims.getSubject());

            QueryWrapper<Order> wrapper = new QueryWrapper<>();
            wrapper.eq("order_no", orderNo).eq("deleted", 0);
            Order order = orderService.getOne(wrapper);

            if (order == null) {
                return Result.error("订单不存在");
            }
            if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
                return Result.error("无权查看该订单");
            }

            return Result.success(order);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
}