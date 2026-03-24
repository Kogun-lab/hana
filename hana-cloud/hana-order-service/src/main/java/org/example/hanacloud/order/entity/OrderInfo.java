package org.example.hanacloud.order.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("order_info")
public class OrderInfo {

    @TableId
    private Long id;
    private String consignee;
    private String consigneeTel;
    private BigDecimal totalAmount;
    private String orderStatus;
    private Long userId;
    private String paymentWay;
    private String deliveryAddress;
    private String orderComment;
    private String outTradeNo;
    private String tradeBody;
    private LocalDateTime createTime;
    private LocalDateTime operateTime;
    private LocalDateTime expireTime;
    private String processStatus;
    private String trackingNo;
    private Long parentOrderId;
    private String imgUrl;
    private Integer provinceId;
    private BigDecimal activityReduceAmount;
    private BigDecimal couponReduceAmount;
    private BigDecimal originalTotalAmount;
    private BigDecimal feightFee;
    private BigDecimal feightFeeReduce;
    private LocalDateTime refundableTime;
}
