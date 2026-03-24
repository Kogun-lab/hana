package org.example.hanacloud.admin.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AdminOrderCard {

    private Long id;
    private Long userId;
    private String consignee;
    private BigDecimal totalAmount;
    private String orderStatus;
    private String processStatus;
    private String paymentWay;
    private LocalDateTime createTime;
}
