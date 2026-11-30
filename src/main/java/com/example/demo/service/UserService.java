package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.User;
import jakarta.servlet.http.HttpSession;

public interface UserService extends IService<User> {

    String sendMsg(String phone, HttpSession session);

    User login(String phone, String code, HttpSession session);
}
