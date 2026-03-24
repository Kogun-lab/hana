package org.example.hanacloud.product.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ProductCard {

    private Long id;
    private String skuName;
    private BigDecimal price;
    private String trademarkName;
    private String defaultImage;
    private boolean sale;
}
