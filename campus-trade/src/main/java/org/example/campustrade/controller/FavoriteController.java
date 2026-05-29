package org.example.campustrade.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.jsonwebtoken.Claims;
import org.example.campustrade.common.Result;
import org.example.campustrade.entity.Favorite;
import org.example.campustrade.entity.Goods;
import org.example.campustrade.service.FavoriteService;
import org.example.campustrade.service.GoodsService;
import org.example.campustrade.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * ClassName: FavoriteController
 *
 * @Author 高宇
 * @Create 2026/5/27 21:38
 * @Version 1.0
 */

@RestController
@RequestMapping("/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private GoodsService goodsService;

    @PostMapping("/toggle")
    public Result toggle(@RequestParam Long goodsId, @RequestHeader("Authorization") String token) {
        try {
            String realToken = token.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(realToken);
            Long userId = Long.valueOf(claims.getSubject());

            QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId).eq("goods_id", goodsId);
            Favorite exist = favoriteService.getOne(wrapper);

            if (exist != null) {
                favoriteService.removeById(exist.getId());
                return Result.success("已取消收藏");
            } else {
                Favorite favorite = new Favorite();
                favorite.setUserId(userId);
                favorite.setGoodsId(goodsId);
                favoriteService.save(favorite);
                return Result.success("收藏成功");
            }
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    @GetMapping("/my")
    public Result myFavorites(@RequestHeader("Authorization") String token) {
        try {
            String realToken = token.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(realToken);
            Long userId = Long.valueOf(claims.getSubject());

            QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId).eq("deleted", 0).orderByDesc("create_time");
            List<Favorite> list = favoriteService.list(wrapper);

            List<Long> goodsIds = list.stream().map(Favorite::getGoodsId).collect(Collectors.toList());
            if (goodsIds.isEmpty()) {
                return Result.success(list);
            }
            List<Goods> goodsList = goodsService.listByIds(goodsIds);
            return Result.success(goodsList);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
}
