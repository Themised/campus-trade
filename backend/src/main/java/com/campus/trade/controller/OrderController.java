package com.campus.trade.controller;

import com.campus.trade.entity.Order;
import com.campus.trade.service.OrderService;
import com.campus.trade.util.JwtUtil;
import com.campus.trade.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/order")
public class OrderController {
    @Autowired
    private OrderService orderService;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/create")
    public Result<Void> createOrder(@RequestHeader("Authorization") String token, @RequestBody Order orderRequest) {
        try {
            String jwt = token.replace("Bearer ", "");
            Long buyerId = jwtUtil.getUserIdFromToken(jwt);
            orderService.createOrder(orderRequest.getProductId(), buyerId, orderRequest.getMeetingTime(), orderRequest.getMeetingAddress());
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/buyer")
    public Result<List<Order>> getBuyerOrders(@RequestHeader("Authorization") String token) {
        String jwt = token.replace("Bearer ", "");
        Long buyerId = jwtUtil.getUserIdFromToken(jwt);
        List<Order> orders = orderService.getBuyerOrders(buyerId);
        return Result.success(orders);
    }

    @GetMapping("/seller")
    public Result<List<Order>> getSellerOrders(@RequestHeader("Authorization") String token) {
        String jwt = token.replace("Bearer ", "");
        Long sellerId = jwtUtil.getUserIdFromToken(jwt);
        List<Order> orders = orderService.getSellerOrders(sellerId);
        return Result.success(orders);
    }

    @PutMapping("/{id}/complete")
    public Result<Void> completeOrder(@PathVariable Long id) {
        orderService.completeOrder(id);
        return Result.success();
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return Result.success();
    }
}
