package com.zoo.service.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zoo.mapper.UserMapper;
import com.zoo.model.dto.UserLoginDTO;
import com.zoo.model.entity.User;
import com.zoo.properties.WeChatProperties;
import com.zoo.service.UserService;
import com.zoo.utils.HttpClientUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    private static final String WX_LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session";

    @Autowired
    private WeChatProperties weChatProperties;
    @Autowired
    private UserMapper userMapper;
    @Override
    public User wxLogin(UserLoginDTO userLoginDTO) {
        // 获取openid
        String openid = getOpenid(userLoginDTO.getCode());
        // 判断openid是否为空，为空返回异常
        if(openid == null){
            throw new RuntimeException("登陆失败");
        }
        // 根据openid查询用户是否为新用户
        User user = userMapper.getByOpenid(openid);
        // 如果是新用户，自动完成注册
        if(user==null){
            user = User.builder()
                    .openid(openid)
                    .build();
            userMapper.insert(user);
        }
        // 返回用户信息
        return user;
    }

    private String getOpenid(String code){
        Map<String, String> map=new HashMap<>();
        map.put("appid", weChatProperties.getAppId());
        map.put("secret", weChatProperties.getAppSecret());
        map.put("js_code", code);
        map.put("grant_type", "authorization_code");
        String json = HttpClientUtil.doGet(WX_LOGIN_URL, map);
        JSONObject jsonObject = JSON.parseObject(json);// 将json字符串转为json对象
        return jsonObject.getString("openid");
    }
}
