package com.campus.trade.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.trade.entity.Favorite;
import com.campus.trade.entity.Product;
import com.campus.trade.mapper.FavoriteMapper;
import com.campus.trade.mapper.ProductMapper;
import com.campus.trade.util.JwtUtil;
import com.campus.trade.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {
    @Autowired
    private FavoriteMapper favoriteMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/add")
    public Result<Void> addFavorite(@RequestHeader("Authorization") String token, @RequestParam Long productId) {
        try {
            String jwt = token.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(jwt);

            // 检查是否已收藏
            QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId).eq("product_id", productId);
            if (favoriteMapper.selectCount(wrapper) > 0) {
                return Result.error("已经收藏过了");
            }

            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setProductId(productId);
            favoriteMapper.insert(favorite);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/remove")
    public Result<Void> removeFavorite(@RequestHeader("Authorization") String token, @RequestParam Long productId) {
        try {
            String jwt = token.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(jwt);

            QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId).eq("product_id", productId);
            favoriteMapper.delete(wrapper);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<List<Product>> getFavorites(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            String jwt = token.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(jwt);

            QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId);
            wrapper.orderByDesc("create_time");
            List<Favorite> favorites = favoriteMapper.selectList(wrapper);

            List<Product> products = new ArrayList<>();
            for (Favorite favorite : favorites) {
                Product product = productMapper.selectById(favorite.getProductId());
                if (product != null) {
                    products.add(product);
                }
            }

            return Result.success(products);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/check/{productId}")
    public Result<Boolean> checkFavorite(@RequestHeader("Authorization") String token, @PathVariable Long productId) {
        try {
            String jwt = token.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(jwt);

            QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId).eq("product_id", productId);
            boolean isFavorite = favoriteMapper.selectCount(wrapper) > 0;
            return Result.success(isFavorite);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
