package com.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.pojo.dto.LoginRequest;
import com.pojo.dto.LoginResponse;
import com.pojo.entity.SysUser;
import com.mapper.SysUserMapper;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;

    @Value("${instantgo.jwt.expiration}")
    private Long expiration;

    public LoginResponse login(LoginRequest request) {

        // 1. 根据用户名查询用户
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, request.getUsername())
        );

        // 2. 检查用户并验证 BCrypt 密码
        if (user == null || !passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash()
        )) {
            throw new BadCredentialsException("用户名或密码错误");
        }

        // 3. 签发 JWT
        String token = jwtTokenService.generateToken(
                user.getId(),
                user.getRole()
        );

        // 4. 返回登录结果
        return new LoginResponse(
                token,
                "Bearer",
                expiration,
                user.getId(),
                user.getUsername(),
                user.getRole()
        );
    }
}
