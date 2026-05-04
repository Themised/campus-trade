package com.campus.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.campus.trade.entity.Order;
import com.campus.trade.entity.Product;
import com.campus.trade.mapper.OrderMapper;
import com.campus.trade.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private ProductMapper productMapper;

    @Transactional
    public void createOrder(Long productId, Long buyerId, String meetingTime, String meetingAddress) {
        Product product = productMapper.selectById(productId);
        if (product == null || !"ON_SALE".equals(product.getStatus())) {
            throw new RuntimeException("商品不可购买");
        }

        Order order = new Order();
        order.setProductId(productId);
        order.setBuyerId(buyerId);
        order.setSellerId(product.getUserId());
        order.setStatus("PENDING");
        order.setMeetingTime(meetingTime);
        order.setMeetingAddress(meetingAddress);
        orderMapper.insert(order);

        // 更新商品状态为已售出
        product.setStatus("SOLD");
        productMapper.updateById(product);
    }

    public List<Order> getBuyerOrders(Long buyerId) {
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("buyer_id", buyerId);
        wrapper.orderByDesc("create_time");
        return orderMapper.selectList(wrapper);
    }

    public List<Order> getSellerOrders(Long sellerId) {
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("seller_id", sellerId);
        wrapper.orderByDesc("create_time");
        return orderMapper.selectList(wrapper);
    }

    @Transactional
    public void completeOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order != null) {
            order.setStatus("COMPLETED");
            order.setCompleteTime(LocalDateTime.now());
            orderMapper.updateById(order);

            Product product = productMapper.selectById(order.getProductId());
            if (product != null) {
                product.setStatus("SOLD");
                productMapper.updateById(product);
            }
        }
    }

    public void cancelOrder(Long orderId) {
        Order order = new Order();
        order.setId(orderId);
        order.setStatus("CANCELLED");
        orderMapper.updateById(order);
    }
}
