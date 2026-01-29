package com.example.ForgotPasssword.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;
    private String password;
   
    private int otpAttempts;
    private LocalDateTime otpLockTime;


    @Column(name = "reset_otp")
    private String resetOtp;

    @Column(name = "otp_expiry")
    private LocalDateTime otpExpiry;

    // ===== Getters and Setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getResetOtp() { return resetOtp; }
    public void setResetOtp(String resetOtp) { this.resetOtp = resetOtp; }

    public LocalDateTime getOtpExpiry() { return otpExpiry; }
    public void setOtpExpiry(LocalDateTime otpExpiry) { this.otpExpiry = otpExpiry; }
	public int getOtpAttempts() {
		return otpAttempts;
	}
	public void setOtpAttempts(int otpAttempts) {
		this.otpAttempts = otpAttempts;
	}
	public LocalDateTime getOtpLockTime() {
		return otpLockTime;
	}
	public void setOtpLockTime(LocalDateTime otpLockTime) {
		this.otpLockTime = otpLockTime;
	}
}
