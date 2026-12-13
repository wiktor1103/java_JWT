package com.example.helpdesk.auth;

import com.example.helpdesk.auth.dto.AuthResponse;
import com.example.helpdesk.auth.dto.LoginRequest;
import com.example.helpdesk.security.JwtService;
import com.example.helpdesk.user.User;
import com.example.helpdesk.user.UserMapper;
import com.example.helpdesk.user.UserRepository;
import com.example.helpdesk.user.UserService;
import com.example.helpdesk.user.dto.CreateUserRequest;
import com.example.helpdesk.user.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService,
                          UserService userService, UserRepository userRepository, UserMapper userMapper) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userService = userService;
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@RequestBody @Valid CreateUserRequest request) {
        User user = userService.createUser(request.username(), request.email(), request.password());
        return userMapper.toResponse(user);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody @Valid LoginRequest request) {
        // Złe hasło lub login -> BadCredentialsException -> 401 w GlobalExceptionHandler.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        User user = userRepository.findByUsername(request.username()).orElseThrow();
        String token = jwtService.generateToken(user);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationSeconds());
    }
}
