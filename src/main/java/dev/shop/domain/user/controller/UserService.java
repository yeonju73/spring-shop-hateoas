package dev.shop.domain.user.controller;

import dev.shop.domain.user.dao.UserRepository;
import dev.shop.domain.user.domain.User;
import dev.shop.domain.user.dto.request.UserLoginRequest;
import dev.shop.domain.user.dto.request.UserRegisterRequest;
import dev.shop.global.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public String login(UserLoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다."));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("비밀번호가 올바르지 않습니다.");
        }

        return jwtUtils.createToken(user.getId());
    }

    public void register(UserRegisterRequest userRegisterRequest) {
        String password = passwordEncoder.encode(userRegisterRequest.password());

        User user = User.builder()
                .email(userRegisterRequest.email())
                .password(password)
                .build();

        userRepository.save(user);
    }
}
