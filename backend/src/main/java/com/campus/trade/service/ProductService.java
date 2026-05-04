package com.campus.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.trade.dto.ProductDTO;
import com.campus.trade.entity.Product;
import com.campus.trade.mapper.ProductMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    @Autowired
    private ProductMapper productMapper;

    public void publishProduct(ProductDTO dto, Long userId) {
        Product product = new Product();
        BeanUtils.copyProperties(dto, product);
        product.setUserId(userId);
        product.setStatus("ON_SALE");
        product.setViewCount(0);
        productMapper.insert(product);
    }

    public IPage<Product> getProductList(Integer page, Integer size, Long categoryId, String keyword) {
        Page<Product> pageObj = new Page<>(page, size);
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("status", "ON_SALE");
        if (categoryId != null) {
            wrapper.eq("category_id", categoryId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            // 支持按标题、描述搜索，同时支持通过分类名称搜索
            wrapper.and(w -> w.like("title", keyword)
                    .or().like("description", keyword)
                    .or().exists("SELECT 1 FROM category c WHERE c.id = product.category_id AND c.name LIKE CONCAT('%', '" + keyword + "', '%')"));
        }
        wrapper.orderByDesc("create_time");
        return productMapper.selectPage(pageObj, wrapper);
    }

    public Product getProductById(Long id) {
        Product product = productMapper.selectById(id);
        if (product != null) {
            product.setViewCount(product.getViewCount() + 1);
            productMapper.updateById(product);
        }
        return product;
    }

    public IPage<Product> getUserProducts(Long userId, Integer page, Integer size) {
        Page<Product> pageObj = new Page<>(page, size);
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.orderByDesc("create_time");
        return productMapper.selectPage(pageObj, wrapper);
    }

    public void updateProduct(Long id, ProductDTO dto) {
        Product product = new Product();
        BeanUtils.copyProperties(dto, product);
        product.setId(id);
        productMapper.updateById(product);
    }

    public void deleteProduct(Long id) {
        productMapper.deleteById(id);
    }

    public void updateProductStatus(Long id, String status) {
        Product product = new Product();
        product.setId(id);
        product.setStatus(status);
        productMapper.updateById(product);
    }
}
