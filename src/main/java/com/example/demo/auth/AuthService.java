package com.example.demo.auth;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.demo.common.EmailService;
import com.example.demo.users.User;
import com.example.demo.users.UserRepository;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final EmailService emailService;

    public User getCurrentUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        UUID userId = (UUID) authentication.getPrincipal();
        
        return userRepository.findById(userId).orElse(null);
    }
    
    public LoginResponse login(LoginRequest request) {
         authenticationManager.authenticate(
             new UsernamePasswordAuthenticationToken(
                 request.getEmail(), 
                 request.getPassword()
             )
         );
         
         var user = userRepository.findByEmail(request.getEmail()).orElseThrow();
         
         if (!user.isVerified()) {
             sendOtp(user);
             throw new BadCredentialsException("Account not verified");
         }
         
         var accessToken = jwtService.generateAccessToken(user);
         var refreshToken = jwtService.generateRefreshToken(user);
         
         return new LoginResponse(accessToken, refreshToken);
    }
    
    public boolean verify(VerifyUserRequest request) {
        var user = userRepository.findByEmail(request.getEmail()).orElseThrow();
        
        if (user.isVerified()) {
            throw new UserAlreadyVerifiedException("User is already verified");
        }
        
        if (!user.getVerificationCode().equals(request.getCode()) 
            || user.getVerificationCodeExpiration().isBefore(LocalDateTime.now())) {
            throw new BadCredentialsException("Invalid or expired OTP"); 
        }
        
        user.setVerified(true);
        user.setVerificationCode(null);
        user.setVerificationCodeExpiration(null);
        userRepository.save(user);
        
        return true;
    }
    
    public void sendOtp(User user) {
        final int OTP_EXPIRATION_TIME = 5;
        
        String code = String.valueOf(new Random().nextInt(900000) + 100000);
        user.setVerificationCode(code);
        user.setVerificationCodeExpiration(LocalDateTime.now().plusMinutes(OTP_EXPIRATION_TIME));
        userRepository.save(user);
        
        emailService.send(
            user.getEmail(),
            "Your Login Verification Code",
            "Your verification code is: " + code + "\nThis code expires in " + OTP_EXPIRATION_TIME + " minutes."
        );
    }
    
    public Jwt refreshAccessToken(String refreshToken) {
        var jwt = jwtService.parseToken(refreshToken);
        if (jwt == null || jwt.isExpired()) {
            throw new BadCredentialsException("Invalid refresh token");
        }
        
        var user = userRepository.findById(jwt.getUserId()).orElseThrow();
        return jwtService.generateAccessToken(user);
    }
}
