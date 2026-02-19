package com.school.userservice.dto;

import com.school.userservice.entity.Role;
import lombok.Data;

@Data
public class RegisterRequest {

    private String name;
    private String email;
    private String password;

}
