package org.example.hanacloud.product.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class BaseTrademark {

    private Long id;
    private String tmName;
    private String logoUrl;
    private LocalDateTime createTime;
    private LocalDateTime operateTime;
}
