package org.example.hanacloud.admin.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AdminProductCard {

    private Long id;
    private String skuName;
    private BigDecimal price;
    private String trademarkName;
    private String defaultImage;
    private boolean sale;
    private LocalDateTime createTime;
}
