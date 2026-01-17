package com.edulib.gosogois.config;

import com.edulib.gosogois.model.Account;
import com.edulib.gosogois.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    // Giả định bạn muốn sử dụng AccountRepository đã gửi trước đó
    private final AccountRepository accountRepository;

    // Giả định: AccountRepository có phương thức findByUsername/findByEmail.
    // Dựa vào hình ảnh bạn sử dụng findByEmail, tôi sẽ dùng findByEmail() trong logic tìm kiếm.

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Account account = accountRepository.findByUsername(username);
        if (account == null) {
            throw new UsernameNotFoundException("User not existed");
        }
        // 3. Nếu tìm thấy, tạo đối tượng UserDetails
        return User.withUsername(account.getUsername())
                .password(account.getPassword())
                .roles(account.getRole().name()) // Nếu getRole() trả về một String như "USER"
                .build();
    }
}