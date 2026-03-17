package com.zoo.service;

import com.zoo.model.dto.UserLoginDTO;
import com.zoo.model.entity.User;

public interface UserService {
    User wxLogin(UserLoginDTO userLoginDTO);
}
