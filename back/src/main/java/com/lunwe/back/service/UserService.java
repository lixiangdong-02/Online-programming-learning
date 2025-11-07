package com.lunwe.back.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lunwe.back.shiti.User;

public interface UserService extends IService<User> {
    /**
     * 根据用户名查询用户
     */
    User getByUsername(String username);

    /**
     * 用户登录校验
     * @param username 用户名
     * @param password 密码（明文）
     * @return 用户信息，如果校验失败返回null
     */
//    User login(String username, String password);

    /**
     * 用户注册
     *
     * @param user 用户信息
     * @return
     */
    User register(User user);

    User getByEmail(String email);
}
