package com.campus.trade.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductDTO {
    private String title;
    private String description;
    private String images;
    private BigDecimal price;
    private Boolean bargain;
    private Long categoryId;
}
