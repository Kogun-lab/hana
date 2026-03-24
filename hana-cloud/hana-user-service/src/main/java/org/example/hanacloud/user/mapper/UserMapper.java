package org.example.hanacloud.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.hanacloud.user.entity.User;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
