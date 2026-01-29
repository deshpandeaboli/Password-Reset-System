🔐 Forgot Password System – Spring Boot

A secure Forgot Password & OTP Verification system built using Spring Boot, Spring Security, JPA, MySQL, and Thymeleaf.

This module allows users to reset their password safely using email-based OTP verification.

🚀 Features

✔ User requests password reset using email
✔ System generates a 6-digit OTP
✔ OTP is sent via email
✔ OTP expires after 1 minute
✔ User can resend OTP (new OTP saved in DB)
✔ Maximum 3 wrong OTP attempts
✔ Account locked for 5 minutes after 3 failed attempts
✔ Strong password validation rules
✔ Password stored securely using BCrypt hashing

🛠 Tech Stack

Backend: Spring Boot

Security: Spring Security + BCrypt

Database: MySQL

ORM: Spring Data JPA (Hibernate)

Frontend: Thymeleaf + HTML/CSS

Mail Service: JavaMailSender (SMTP)

🔁 Forgot Password Flow

User clicks Forgot Password

Enters registered email

System:

Generates OTP

Stores OTP + expiry time in database

Sends OTP to email

User enters OTP

System checks:

OTP correctness

Expiry time

Attempt limit

If valid → user is taken to Reset Password page

User sets new password → password is encrypted and saved

🔒 Security Features
🔑 OTP Security

6-digit random OTP

Valid for 1 minute only

Resending OTP invalidates the old one

3 wrong attempts → locked for 5 minutes

🔐 Password Rules

Password must contain:

Minimum 8 characters

At least 1 uppercase letter

At least 1 lowercase letter

At least 1 number

At least 1 special character

Regex used:

^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$

🧂 Password Storage

Passwords are NOT stored in plain text.
They are encrypted using BCrypt, producing values like:

$2a$10$kKkp/A4U3pAB8/g3CZzTfuwPnQa.JuWtAJd3DCohMKFhwq0EH54XO


This ensures strong protection even if the database is exposed.

🗄 Database Fields Used
Field	Purpose
resetOtp	Stores generated OTP
otpExpiry	OTP expiration timestamp
otpAttempts	Number of wrong attempts
otpLockTime	Lock time after too many failures
password	Encrypted password
⚙️ Setup Instructions
1️⃣ Clone Repository
git clone https://github.com/your-username/your-repo-name.git
cd your-repo-name

2️⃣ Configure Database

Update application.properties:

spring.datasource.url=jdbc:mysql://localhost:3306/forgot_password_db
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update

3️⃣ Configure Email (SMTP)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your_email@gmail.com
spring.mail.password=your_app_password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true


⚠ Use Gmail App Password, not your real Gmail password.

4️⃣ Run Application

From IDE or:

mvn spring-boot:run


App runs on:

http://localhost:8080

📚 Learning Outcomes

This project demonstrates:

Secure password reset design

OTP lifecycle handling

Login security best practices

Spring Security integration

Password hashing with BCrypt

Account lock mechanism

👩‍💻 Author

Aboli Deshpande
Spring Boot | Java | Backend Development