# Exception Handling Usage Examples

## How to Use Custom Exceptions in Your Code

### 1. In Service Layer - ResourceNotFoundException

```java
@Service
public class StudentServiceImpl implements StudentService {
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Override
    public Student getById(Long id) {
        return studentRepository.findById(id)
            .orElseThrow(() -> 
                new ResourceNotFoundException("Student not found with ID: " + id)
            );
    }
    
    @Override
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
            .orElseThrow(() -> 
                new ResourceNotFoundException("Cannot delete. Student not found with ID: " + id)
            );
        studentRepository.delete(student);
    }
}
```

### 2. In Auth Service - DuplicateResourceException

```java
@Service
public class AuthServiceImpl implements AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public UserDTO signupUser(UserRegisterRequest request) {
        // Check if username already exists
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new DuplicateResourceException(
                "Username '" + request.getUsername() + "' is already taken"
            );
        }
        
        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        // ... rest of the code
        
        return userDTO;
    }
}
```

### 3. In Auth Service - BadCredentialsException

```java
@Service
public class AuthServiceImpl implements AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public LoginResponse login(UserLoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> 
                new BadCredentialsException("Invalid username or password")
            );
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }
        
        // Generate token and return response
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        return new LoginResponse(token, user.getUsername(), user.getRole().name());
    }
}
```

### 4. In Controller - BadRequestException

```java
@RestController
@RequestMapping("/api/students")
public class StudentController {
    
    @Autowired
    private StudentService studentService;
    
    @GetMapping("/search")
    public ResponseEntity<List<Student>> searchStudents(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String course) {
        
        if (name == null && course == null) {
            throw new BadRequestException(
                "At least one search parameter (name or course) is required"
            );
        }
        
        List<Student> students = studentService.search(name, course);
        return ResponseEntity.ok(students);
    }
}
```

### 5. In JWT Filter - UnauthorizedException

```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response,
                                    FilterChain filterChain) 
            throws ServletException, IOException {
        
        try {
            String header = request.getHeader("Authorization");
            
            if (header != null && header.startsWith("Bearer ")) {
                String token = header.substring(7);
                String username = jwtUtil.extractUsername(token);
                
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    User user = userRepository.findByUsername(username)
                        .orElseThrow(() -> 
                            new UnauthorizedException("User not found")
                        );
                    
                    if (!jwtUtil.validateToken(token, username)) {
                        throw new UnauthorizedException("Invalid or expired token");
                    }
                    
                    // Set authentication
                }
            }
            
            filterChain.doFilter(request, response);
            
        } catch (ExpiredJwtException e) {
            // This will be caught by GlobalExceptionHandler
            throw e;
        } catch (SignatureException e) {
            // This will be caught by GlobalExceptionHandler
            throw e;
        }
    }
}
```

### 6. Validation with @Valid in Controller

```java
@RestController
@RequestMapping("/api/students")
public class StudentController {
    
    @PostMapping("/save")
    public ResponseEntity<Student> createStudent(
            @Valid @RequestBody StudentDTO studentDTO) {
        // If validation fails, GlobalExceptionHandler will catch it
        Student saved = studentService.createStudent(studentDTO);
        return ResponseEntity.ok(saved);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentDTO studentDTO) {
        // Validation errors are automatically handled
        Student updated = studentService.updateStudent(id, studentDTO);
        return ResponseEntity.ok(updated);
    }
}
```

## Best Practices

### ✅ DO:
- Use specific exception types for different scenarios
- Provide clear, user-friendly error messages
- Throw exceptions in service layer, not controller
- Use `@Valid` for input validation
- Let GlobalExceptionHandler handle all exceptions

### ❌ DON'T:
- Don't use try-catch in controllers (let global handler catch)
- Don't expose sensitive information in error messages
- Don't return null, throw exceptions instead
- Don't create too many custom exception types
- Don't log passwords or tokens in error messages

## Testing Your Exception Handling

```java
@SpringBootTest
@AutoConfigureMockMvc
public class ExceptionHandlingTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    public void testResourceNotFound() throws Exception {
        mockMvc.perform(get("/api/students/9999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message").exists());
    }
    
    @Test
    public void testValidationError() throws Exception {
        mockMvc.perform(post("/api/students/save")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors.name").exists());
    }
}
```
