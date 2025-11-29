package com.example.demo.service;

import org.springframework.stereotype.Service;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.UserDTO;
import com.example.demo.dto.UserLoginRequest;
import com.example.demo.dto.UserRegisterRequest;

@Service
public interface AuthService 
{
	public UserDTO signupUser(UserRegisterRequest userRegisterRequest);
    public LoginResponse login(UserLoginRequest request);

}
