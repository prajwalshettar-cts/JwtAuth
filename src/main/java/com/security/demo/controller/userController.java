package com.security.demo.controller;

import com.security.demo.model.User;
import com.security.demo.model.UserRequest;
import com.security.demo.repo.UserRepo;
import com.security.demo.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class userController {

    @Autowired
    UserRepo repo;
    @Autowired
    AuthenticationManager auth;
    @Autowired
    JwtService jwt;

    BCryptPasswordEncoder b=new BCryptPasswordEncoder(12);
    @GetMapping("/hello")
    public String hello(){
        return "Hello World";
    }
    @PostMapping("/register")
    public String register(@RequestBody User user){
        user.setPass(b.encode(user.getPass()));
        repo.save(user);
        return "Success";
    }

    @PostMapping("/login")
    public String login(@RequestBody UserRequest user){
        Authentication authentication = auth.authenticate(new UsernamePasswordAuthenticationToken(user.getUname(),user.getPass()));
        if(authentication!=null){
            return jwt.geterateToken(user.getUname());
        }
        return "Invalid";
    }
}
