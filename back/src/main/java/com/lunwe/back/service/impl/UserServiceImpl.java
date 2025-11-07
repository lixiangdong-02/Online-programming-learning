package com.lunwe.back.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lunwe.back.mapper.UserMapper;
import com.lunwe.back.service.UserService;
import com.lunwe.back.shiti.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {


    @Override
    public User getByUsername(String username) {
        User user = this.lambdaQuery()
                .eq(User::getUsername, username)
                .one();
//        System.out.println("查到的用户: " + user);
        return user;
    }
//    @Override
//    public User login(String username, String password) {
//        return null;
//    }
    @Override
    @Transactional
    public User register(User user){
        user.setPassword(user.getPassword());
        user.setEmail(user.getEmail());
        user.setRegisterTime(LocalDateTime.now()) ;
        user.setLastLogin(LocalDateTime.now());
        user.setIsDeleted(0) ;
        baseMapper.insert(user);// MyBatis-Plus 的插入方法
        return user;
    }
    @Override
    public User getByEmail(String email) {
        return this.lambdaQuery()
                .eq(User::getEmail, email)  // 查询 email 字段
                .one();  // 返回单个 User 对象（如果没有则返回 null）
    }
}
