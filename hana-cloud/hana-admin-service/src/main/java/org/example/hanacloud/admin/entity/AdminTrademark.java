package org.example.hanacloud.admin.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("base_trademark")
public class AdminTrademark {

    @TableId
    private Long id;
    private String tmName;
    private String logoUrl;
}
