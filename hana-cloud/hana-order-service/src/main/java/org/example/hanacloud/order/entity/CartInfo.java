package org.example.hanacloud.order.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("cart_info")
public class CartInfo {

    @TableId
    private Long id;
    private String userId;
    private Long skuId;
    private BigDecimal cartPrice;
    private Integer skuNum;
    private String imgUrl;
    private String skuName;
    private Integer isChecked;
    private LocalDateTime createTime;
    private LocalDateTime operateTime;
    private Long isOrdered;
    private LocalDateTime orderTime;
    private String sourceType;
    private Long sourceId;
}
