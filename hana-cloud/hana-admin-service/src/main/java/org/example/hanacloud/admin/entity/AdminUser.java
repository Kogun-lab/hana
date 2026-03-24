package org.example.hanacloud.admin.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("user_info")
public class AdminUser {

    @TableId
    private Long id;

    @TableField("login_name")
    private String username;

    @TableField("nick_name")
    private String nickname;

    @TableField("status")
    private String status;
}
