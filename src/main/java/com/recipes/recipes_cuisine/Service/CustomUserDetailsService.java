package com.recipes.recipes_cuisine.Service;

import com.recipes.recipes_cuisine.Model.User;
import com.recipes.recipes_cuisine.Repository.UserRepository;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public long countAllUser(){
        return userRepository.count();
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        // Tìm user theo username hoặc email
        User user = userRepository.findByUsername(login)
                .or(() -> userRepository.findByEmail(login))
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + login));

        // Nếu bị block thì ném exception
        if ("Block".equalsIgnoreCase(user.getStatus())) {
            throw new LockedException("Tài khoản bạn đã bị khóa");
        }

        // Map roles sang GrantedAuthority
        Set<GrantedAuthority> authorities = user.getRoles()
                .stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());

        // Trả về UserDetails chuẩn của Spring Security
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())       // principal luôn là username
                .password(user.getPassword())       // mật khẩu đã mã hóa
                .authorities(authorities)           // quyền
                .accountLocked(false)               // đã xử lý ở trên bằng exception
                .disabled(false)                    // có thể mở rộng status khác nếu muốn
                .build();
    }

}
