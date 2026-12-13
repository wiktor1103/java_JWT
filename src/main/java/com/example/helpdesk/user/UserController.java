package com.example.helpdesk.user;

import com.example.helpdesk.user.dto.CreateUserRequest;
import com.example.helpdesk.user.dto.UpdateUserRequest;
import com.example.helpdesk.user.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @PostMapping("/users")
    public UserResponse createUser(@RequestBody @Valid CreateUserRequest request) {
        User savedUser = userService.createUser(request.username(), request.email(), request.password());
        return userMapper.toResponse(savedUser);
    }

    @GetMapping("/users")
    public List<UserResponse> getAllUsers() {
       return userService.getAllUsers().stream().map(x -> userMapper.toResponse(x)).toList();

    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        Optional<User> user = userService.getUserById(id);
        if (user.isPresent()) {
            return ResponseEntity.ok(userMapper.toResponse(user.get()));
        } else {
            return ResponseEntity.notFound().build();
        }

    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @RequestBody @Valid UpdateUserRequest user) {
        Optional<User> userUpdate = userService.updateUser(id, user.username(), user.email());
        if (userUpdate.isPresent()) {
            return ResponseEntity.ok(userMapper.toResponse(userUpdate.get()) );
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        if (userService.deleteUser(id)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

}
