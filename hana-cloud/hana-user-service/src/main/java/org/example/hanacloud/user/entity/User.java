package org.example.hanacloud.user.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("user_info")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("login_name")
    private String username;

    @TableField("passwd")
    private String password;

    @TableField("nick_name")
    private String nickname;

    @TableField("name")
    private String name;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "operate_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField("status")
    private String status;

    @TableField("user_level")
    private String userLevel;

    @TableField("phone_num")
    private String phoneNum;

    @TableField("email")
    private String email;

}
