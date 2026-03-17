package com.zoo.mapper;

import com.zoo.annotation.AutoFill;
import com.zoo.model.entity.User;
import com.zoo.model.enums.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {

    @AutoFill(OperationType.INSERT)
    void insert(User user);

    /**
     * 根据微信 openid 查询用户
     */
    User getByOpenid(@Param("openid") String openid);
}
