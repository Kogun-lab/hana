package org.example.hanacloud.admin.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("order_info")
public class AdminOrderInfo {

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
    private LocalDateTime createTime;
    private String processStatus;
    private String trackingNo;
    private String imgUrl;
}
