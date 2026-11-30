package com.example.demo.controller;

import com.example.demo.common.R;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/sendMsg")
    public R<String> sendMsg(@RequestBody User user, HttpSession session) {
        userService.sendMsg(user.getPhone(), session);
        return R.ok("发送成功");
    }

    @PostMapping("/login")
    public R<User> login(@RequestBody Map<String, String> params, HttpSession session) {
        return R.ok(userService.login(params.get("phone"), params.get("code"), session));
    }

    @PostMapping("/loginout")
    public R<String> loginout(HttpSession session) {
        session.removeAttribute("user");
        return R.ok("退出成功");
    }
}
