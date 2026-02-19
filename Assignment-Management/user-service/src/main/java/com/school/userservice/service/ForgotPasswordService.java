package com.school.userservice.service;

import com.school.userservice.dto.ForgotPasswordRequest;
import com.school.userservice.dto.ResetPasswordRequest;
import com.school.userservice.entity.ResetOtp;
import com.school.userservice.entity.User;
import com.school.userservice.repository.ResetOtpRepository;
import com.school.userservice.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Transactional
@Service
public class ForgotPasswordService {

    @Autowired
    private ResetOtpRepository resetOtpRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.otp.expiry-minutes}")
    private int expiryMinutes;

    private String generateOtp() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000); // 6-digit OTP
        return String.valueOf(otp);
    }

    public void sendOtp(ForgotPasswordRequest request) {

        String email = request.getEmail();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        resetOtpRepository.deleteByEmail(email);

        String otp = generateOtp();

        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(expiryMinutes);

        ResetOtp resetOtp = new ResetOtp(email, otp, expiryTime);
        resetOtpRepository.save(resetOtp);

        emailService.sendOtpEmail(email, otp);
    }

    public void resetPassword(ResetPasswordRequest request) {

        String email = request.getEmail();

        ResetOtp resetOtp = resetOtpRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("OTP not found. Please request again."));

        if (LocalDateTime.now().isAfter(resetOtp.getExpiryTime())) {
            resetOtpRepository.deleteByEmail(email);
            throw new RuntimeException("OTP expired. Please request again.");
        }

        if (!resetOtp.getOtp().equals(request.getOtp())) {
            throw new RuntimeException("Invalid OTP");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        resetOtpRepository.deleteByEmail(email);
    }
}
