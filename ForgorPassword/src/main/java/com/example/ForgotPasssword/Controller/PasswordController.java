package com.example.ForgotPasssword.Controller;

import java.time.LocalDateTime;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.ForgotPasssword.model.User;
import com.example.ForgotPasssword.repository.UserRepository;
import com.example.ForgotPasssword.service.EmailService;

@Controller
public class PasswordController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ================= LOGIN PAGE =================
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // ================= HOME PAGE (AFTER LOGIN) =================
    @GetMapping("/home")
    public String homePage() {
        return "home";
    }

    // ================= FORGOT PASSWORD PAGE =================
    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password";
    }

    // ================= VERIFY OTP PAGE =================
    @GetMapping("/verify-otp")
    public String verifyOtpPage(@RequestParam(required = false) String email, Model model) {
        model.addAttribute("email", email);
        return "verify-otp";
    }

    // ================= RESET PASSWORD PAGE =================
    @GetMapping("/reset-password")
    public String resetPasswordPage(@RequestParam String email, Model model) {
        model.addAttribute("email", email);
        return "reset-password";
    }

    // ================= SEND OTP =================
    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam("email") String email, Model model) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            model.addAttribute("message", "User not found!");
            return "forgot-password";
        }

        String otp = String.valueOf(100000 + new Random().nextInt(900000));

        user.setResetOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(1)); // OTP valid 1 min
        user.setOtpAttempts(0);
        user.setOtpLockTime(null);

        userRepository.save(user);
        emailService.sendOtpEmail(email, otp);

        model.addAttribute("email", email);
        model.addAttribute("message", "OTP sent to your email.");
        return "verify-otp";
    }

    // ================= RESEND OTP =================
    @PostMapping("/resend-otp")
    public String resendOtp(@RequestParam("email") String email, Model model) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            model.addAttribute("message", "User not found!");
            return "forgot-password";
        }

        String newOtp = String.valueOf(100000 + new Random().nextInt(900000));

        user.setResetOtp(newOtp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(1));
        user.setOtpAttempts(0);
        user.setOtpLockTime(null);

        userRepository.save(user);
        emailService.sendOtpEmail(email, newOtp);

        model.addAttribute("email", email);
        model.addAttribute("message", "New OTP sent to your email.");
        return "verify-otp";
    }

    // ================= VERIFY OTP =================
    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam("email") String email,
                            @RequestParam("otp") String enteredOtp,
                            Model model) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            model.addAttribute("message", "User not found!");
            return "forgot-password";
        }

        // 🔒 LOCK CHECK
        if (user.getOtpLockTime() != null &&
            user.getOtpLockTime().isAfter(LocalDateTime.now())) {

            model.addAttribute("message", "Too many wrong attempts. Try again after 5 minutes.");
            model.addAttribute("email", email);
            return "verify-otp";
        }

        // ⏳ OTP EXPIRY CHECK
        if (user.getOtpExpiry() == null || user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            model.addAttribute("message", "OTP expired. Request a new one.");
            model.addAttribute("email", email);
            return "forgot-password";
        }

        // ❌ WRONG OTP
        if (!user.getResetOtp().equals(enteredOtp)) {

            int attempts = user.getOtpAttempts() + 1;
            user.setOtpAttempts(attempts);

            if (attempts >= 3) {
                user.setOtpLockTime(LocalDateTime.now().plusMinutes(5)); // LOCK 5 MIN
                user.setOtpAttempts(0);
            }

            userRepository.save(user);

            model.addAttribute("message", "Invalid OTP.");
            model.addAttribute("email", email);
            return "verify-otp";
        }

        // ✅ OTP CORRECT
        user.setOtpAttempts(0);
        user.setOtpLockTime(null);
        userRepository.save(user);

        model.addAttribute("email", email);
        return "reset-password";
    }

    // ================= RESET PASSWORD =================
    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam("email") String email,
                                @RequestParam("newPassword") String newPassword,
                                @RequestParam("confirmPassword") String confirmPassword,
                                Model model) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            model.addAttribute("message", "User not found.");
            return "forgot-password";
        }

        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("message", "Passwords do not match.");
            model.addAttribute("email", email);
            return "reset-password";
        }

        // 🔐 STRONG PASSWORD VALIDATION
        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$";

        if (!newPassword.matches(passwordRegex)) {
            model.addAttribute("message",
                    "Password must be 8+ chars with uppercase, lowercase, number, and special character.");
            model.addAttribute("email", email);
            return "reset-password";
        }

        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            model.addAttribute("message", "New password cannot be same as old password.");
            model.addAttribute("email", email);
            return "reset-password";
        }

        user.setPassword(passwordEncoder.encode(newPassword));

        // Clear OTP after success
        user.setResetOtp(null);
        user.setOtpExpiry(null);
        user.setOtpAttempts(0);
        user.setOtpLockTime(null);

        userRepository.save(user);

        model.addAttribute("message", "Password reset successful. Please login.");
        return "login";
    }
}
