package com.example.helpdesk.user.dto;

import com.example.helpdesk.user.Role;

public record UserResponse(Long id, String username, String email, Role role) {
}
