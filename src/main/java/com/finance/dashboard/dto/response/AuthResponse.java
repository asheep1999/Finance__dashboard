package com.finance.dashboard.dto.response;

import com.finance.dashboard.entity.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {
    private String token;
    private String tokenType;
    private String username;
    private String email;
    private Role role;
}
