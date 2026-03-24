package org.example.hanacloud.order.vo;

import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

@Data
public class CartOverviewResponse {

    private String userId;
    private Integer itemCount;
    private Integer checkedItemCount;
    private BigDecimal totalAmount;
    private BigDecimal checkedAmount;
    private List<CartItemResponse> items;
}
