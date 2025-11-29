package com.example.demo.serviceImpl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.demo.Entity.Role;
import com.example.demo.Entity.User;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.UserDTO;
import com.example.demo.dto.UserLoginRequest;
import com.example.demo.dto.UserRegisterRequest;
import com.example.demo.jwt.JwtUtil;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.AuthService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;


    @Override
	public UserDTO signupUser(UserRegisterRequest userRegisterRequest) 
	{
		if (userRepository.findByUsername(userRegisterRequest.getUsername()).isPresent()) 
		{
            throw new RuntimeException("Username already exists: " + userRegisterRequest.getUsername());
        }

        User user = new User();
        user.setUsername(userRegisterRequest.getUsername());
        user.setPassword(passwordEncoder.encode(userRegisterRequest.getPassword()));
        user.setRole(Role.valueOf(userRegisterRequest.getRole())); 
        User savedUser = userRepository.save(user);
        return mapToDTO(savedUser);
	}
	
	 private UserDTO mapToDTO(User user) 
	 {
	        UserDTO dto = new UserDTO();
	        dto.setId(user.getId());
	        dto.setUsername(user.getUsername());
	        dto.setRole(user.getRole().name());
	        return dto;
	  }

	 
	    @Override
	    public LoginResponse login(UserLoginRequest request) {

	        User user = userRepository.findByUsername(request.getUsername())
	                .orElseThrow(() -> new RuntimeException("Invalid username or password!"));

	        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) 
	        {
	            throw new RuntimeException("Invalid username or password!");
	        }

	        String token = jwtUtil.generateToken(
	                user.getUsername(),
	                user.getRole().name()
	        );

	        LoginResponse response = new LoginResponse();
	        response.setToken(token);
	        response.setUsername(user.getUsername());
	        response.setRole(user.getRole().name());
            return response;
	    }
}
