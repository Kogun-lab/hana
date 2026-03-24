package org.example.hanacloud.product.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ProductDetailResponse {

    private Long id;
    private String skuName;
    private String skuDesc;
    private BigDecimal price;
    private BigDecimal weight;
    private Long trademarkId;
    private String trademarkName;
    private Long category3Id;
    private String defaultImage;
    private boolean sale;
}
