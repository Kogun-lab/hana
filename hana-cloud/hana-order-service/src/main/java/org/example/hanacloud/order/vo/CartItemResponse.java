package org.example.hanacloud.order.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class CartItemResponse {

    private Long id;
    private Long skuId;
    private String skuName;
    private Integer skuNum;
    private BigDecimal cartPrice;
    private String imgUrl;
    private boolean checked;
    private boolean ordered;
    private BigDecimal lineAmount;
}
