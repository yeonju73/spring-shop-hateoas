package dev.shop.domain.user.controller;

import dev.shop.domain.user.dao.UserRepository;
import dev.shop.domain.user.domain.User;
import dev.shop.domain.user.dto.request.UserRegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public void register(UserRegisterRequest userRegisterRequest) {
        String password = passwordEncoder.encode(userRegisterRequest.password());

        User user = User.builder()
                .email(userRegisterRequest.email())
                .password(password)
                .build();

        userRepository.save(user);
    }
}
