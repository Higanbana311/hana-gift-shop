package com.hana.giftshop.service;

import com.hana.giftshop.model.User;
import com.hana.giftshop.model.enums.UserRole;
import com.hana.giftshop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + email));
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }

    @Transactional
    public User register(String email, String password, String fullName, String phone) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email đã được sử dụng");
        }
        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(password))
                .fullName(fullName)
                .phone(phone)
                .role(UserRole.USER)
                .build();
        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Page<User> getAllUsers(String keyword, String role, int page) {
        Pageable pageable = PageRequest.of(page, 15, Sort.by("createdAt").descending());
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        boolean hasRole = role != null && !role.isBlank();

        if (hasRole) {
            UserRole userRole = UserRole.valueOf(role);
            return hasKeyword
                    ? userRepository.searchUsersByRole(keyword.trim(), userRole, pageable)
                    : userRepository.findByRole(userRole, pageable);
        }
        return hasKeyword
                ? userRepository.searchUsers(keyword.trim(), pageable)
                : userRepository.findAll(pageable);
    }

    public long countByRole(UserRole role) {
        return userRepository.countByRole(role);
    }

    @Transactional
    public void toggleVip(Long id) {
        userRepository.findById(id).ifPresent(u -> {
            u.setVip(!u.isVip());
            userRepository.save(u);
        });
    }

    @Transactional
    public void toggleRole(Long id) {
        userRepository.findById(id).ifPresent(u -> {
            u.setRole(u.getRole() == UserRole.ADMIN ? UserRole.USER : UserRole.ADMIN);
            userRepository.save(u);
        });
    }

    @Transactional
    public void resetPassword(Long id, String newPassword) {
        userRepository.findById(id).ifPresent(u -> {
            u.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(u);
        });
    }

    @Transactional
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Transactional
    public User updateProfile(User user) {
        return userRepository.save(user);
    }

    /** Người dùng tự đổi mật khẩu: xác minh mật khẩu hiện tại trước khi đổi. */
    @Transactional
    public void changePassword(String email, String currentPassword, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 6 ký tự");
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản"));
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không đúng");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}
