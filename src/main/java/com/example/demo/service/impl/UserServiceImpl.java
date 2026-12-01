package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.common.CustomException;
import com.example.demo.dao.UserDao;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserDao, User> implements UserService {

    private static final SecureRandom RANDOM = new SecureRandom();

    /** 验证码有效期 5 分钟 */
    private static final long CODE_EXPIRE_MS = 5 * 60 * 1000L;

    @Override
    public String sendMsg(String phone, HttpSession session) {
        if (phone == null || phone.isBlank()) {
            throw new CustomException("手机号不能为空");
        }
        String code = String.valueOf(1000 + RANDOM.nextInt(9000));
        session.setAttribute("code:" + phone, code);
        session.setAttribute("codeTime:" + phone, System.currentTimeMillis());
        // 本项目未接入短信网关，验证码输出到服务端日志便于本地联调
        log.info("短信验证码 phone={}, code={}", phone, code);
        return code;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User login(String phone, String code, HttpSession session) {
        if (phone == null || phone.isBlank()) {
            throw new CustomException("手机号不能为空");
        }
        Object expected = session.getAttribute("code:" + phone);
        Object sentAt = session.getAttribute("codeTime:" + phone);
        if (expected == null || sentAt == null) {
            throw new CustomException("请先获取验证码");
        }
        if (System.currentTimeMillis() - ((Long) sentAt) > CODE_EXPIRE_MS) {
            session.removeAttribute("code:" + phone);
            session.removeAttribute("codeTime:" + phone);
            throw new CustomException("验证码已过期，请重新获取");
        }
        if (!expected.toString().equals(code)) {
            throw new CustomException("验证码错误");
        }

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getPhone, phone);
        User user = getOne(queryWrapper, false);
        if (user == null) {
            user = new User();
            user.setId(IdWorker.getId());
            user.setPhone(phone);
            user.setStatus(1);
            save(user);
        }
        if (Integer.valueOf(0).equals(user.getStatus())) {
            throw new CustomException("账号已被禁用");
        }
        session.setAttribute("user", user.getId());
        session.removeAttribute("code:" + phone);
        session.removeAttribute("codeTime:" + phone);
        return user;
    }
}
