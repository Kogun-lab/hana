package org.example.hanacloud.order.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class OrderDetailResponse {

    private Long id;
    private Long userId;
    private String consignee;
    private String consigneeTel;
    private BigDecimal totalAmount;
    private String orderStatus;
    private String processStatus;
    private String paymentWay;
    private String deliveryAddress;
    private String orderComment;
    private String trackingNo;
    private LocalDateTime createTime;
    private LocalDateTime expireTime;
    private String imgUrl;
    private BigDecimal originalTotalAmount;
    private BigDecimal activityReduceAmount;
    private BigDecimal couponReduceAmount;
}
