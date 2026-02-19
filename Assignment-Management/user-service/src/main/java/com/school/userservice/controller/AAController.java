package com.school.userservice.controller;

import com.school.userservice.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class AAController {

    @GetMapping("/secure")
    public String yoyo(){
        return "JWT successfully Working";
    }
}
