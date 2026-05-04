package com.campus.trade.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.campus.trade.entity.*;
import com.campus.trade.mapper.*;
import com.campus.trade.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    @Autowired
    private AnnouncementMapper announcementMapper;
    @Autowired
    private CarouselMapper carouselMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private OrderMapper orderMapper;

    @GetMapping("/announcement/list")
    public Result<List<Announcement>> getAnnouncements() {
        QueryWrapper<Announcement> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        return Result.success(announcementMapper.selectList(wrapper));
    }

    @PostMapping("/announcement")
    public Result<Void> createAnnouncement(@RequestBody Announcement announcement) {
        announcementMapper.insert(announcement);
        return Result.success();
    }

    @PutMapping("/announcement/{id}")
    public Result<Void> updateAnnouncement(@PathVariable Long id, @RequestBody Announcement announcement) {
        announcement.setId(id);
        announcementMapper.updateById(announcement);
        return Result.success();
    }

    @DeleteMapping("/announcement/{id}")
    public Result<Void> deleteAnnouncement(@PathVariable Long id) {
        announcementMapper.deleteById(id);
        return Result.success();
    }

    @GetMapping("/carousel/list")
    public Result<List<Carousel>> getCarousels() {
        QueryWrapper<Carousel> wrapper = new QueryWrapper<>();
        wrapper.orderByAsc("sort");
        return Result.success(carouselMapper.selectList(wrapper));
    }

    @PostMapping("/carousel")
    public Result<Void> createCarousel(@RequestBody Carousel carousel) {
        carouselMapper.insert(carousel);
        return Result.success();
    }

    @PutMapping("/carousel/{id}")
    public Result<Void> updateCarousel(@PathVariable Long id, @RequestBody Carousel carousel) {
        carousel.setId(id);
        carouselMapper.updateById(carousel);
        return Result.success();
    }

    @DeleteMapping("/carousel/{id}")
    public Result<Void> deleteCarousel(@PathVariable Long id) {
        carouselMapper.deleteById(id);
        return Result.success();
    }

    @GetMapping("/category/list")
    public Result<List<Category>> getCategories() {
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        wrapper.orderByAsc("sort");
        return Result.success(categoryMapper.selectList(wrapper));
    }

    @PostMapping("/category")
    public Result<Void> createCategory(@RequestBody Category category) {
        categoryMapper.insert(category);
        return Result.success();
    }

    @PutMapping("/category/{id}")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryMapper.updateById(category);
        return Result.success();
    }

    @DeleteMapping("/category/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryMapper.deleteById(id);
        return Result.success();
    }

    @GetMapping("/user/list")
    public Result<List<User>> getUsers() {
        return Result.success(userMapper.selectList(null));
    }

    @PutMapping("/user/{id}/ban")
    public Result<Void> banUser(@PathVariable Long id) {
        User user = new User();
        user.setId(id);
        user.setStatus("BANNED");
        userMapper.updateById(user);
        return Result.success();
    }

    @PutMapping("/user/{id}/unban")
    public Result<Void> unbanUser(@PathVariable Long id) {
        User user = new User();
        user.setId(id);
        user.setStatus("NORMAL");
        userMapper.updateById(user);
        return Result.success();
    }

    @PutMapping("/user/{id}/publish")
    public Result<Void> togglePublish(@PathVariable Long id, @RequestParam Boolean canPublish) {
        User user = new User();
        user.setId(id);
        user.setCanPublish(canPublish);
        userMapper.updateById(user);
        return Result.success();
    }

    @GetMapping("/order/list")
    public Result<List<Order>> getOrders() {
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        return Result.success(orderMapper.selectList(wrapper));
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("userCount", userMapper.selectCount(null));
        stats.put("productCount", productMapper.selectCount(null));

        List<Category> categories = categoryMapper.selectList(null);
        Map<String, Integer> categoryStats = new HashMap<>();
        for (Category category : categories) {
            QueryWrapper<Product> wrapper = new QueryWrapper<>();
            wrapper.eq("category_id", category.getId());
            int count = productMapper.selectCount(wrapper).intValue();
            categoryStats.put(category.getName(), count);
        }
        stats.put("categoryStats", categoryStats);

        return Result.success(stats);
    }
}
