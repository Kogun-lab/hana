package org.example.hanacloud.admin.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("sku_info")
public class AdminSkuInfo {

    @TableId
    private Long id;
    private BigDecimal price;
    private String skuName;
    private String skuDesc;
    private Long tmId;
    private Long category3Id;
    private String skuDefaultImg;
    private Integer isSale;
    private LocalDateTime createTime;
}
