package com.customer.portal.user.bootstrap;

import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.customer.portal.user.entity.User;
import com.customer.portal.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserSeeder implements ApplicationRunner {
  private record UserSeed(String email, String password) {
  }

  private static final List<UserSeed> DEFAULT_USERS = List.of(
      new UserSeed("admin@mail.com", "Password123!"),
      new UserSeed("admin2@mail.com", "Password123!"));
  private final UserRepository userRepository;

  private final PasswordEncoder passwordEncoder;

  @Override
  public void run(ApplicationArguments args) {
    DEFAULT_USERS.forEach(userSeed -> userRepository.findByEmail(userSeed.email)
        .orElseGet(() -> userRepository.save(User.builder()
            .email(userSeed.email)
            .password(passwordEncoder.encode(userSeed.password))
            .build())));
  }
}
