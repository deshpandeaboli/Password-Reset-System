package com.example.ForgotPasssword.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.ForgotPasssword.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);
    User findByResetOtp(String resetOtp);
}
