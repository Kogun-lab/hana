package org.example.hanacloud.admin.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class AdminDashboardResponse {

    private Long totalUsers;
    private Long totalProducts;
    private Long onSaleProducts;
    private Long totalOrders;
    private Long paidOrders;
    private BigDecimal recentOrderAmount;
}
