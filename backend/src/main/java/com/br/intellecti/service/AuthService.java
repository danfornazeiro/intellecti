package com.br.intellecti.service;

import com.br.intellecti.config.springSecurity.TokenService;
import com.br.intellecti.dto.login.LoginRequest;
import com.br.intellecti.dto.login.LoginResponse;
import com.br.intellecti.dto.register.student.StudentRequestDTO;
import com.br.intellecti.dto.register.student.StudentResponseDTO;
import com.br.intellecti.dto.register.teacher.TeacherRequestDTO;
import com.br.intellecti.dto.register.teacher.TeacherResponseDTO;
import com.br.intellecti.exception.BadRequestException;
import com.br.intellecti.exception.ConflictException;
import com.br.intellecti.models.enums.Role;
import com.br.intellecti.models.users.Student;
import com.br.intellecti.models.users.Teacher;
import com.br.intellecti.models.users.User;
import com.br.intellecti.repository.StudentRepository;
import com.br.intellecti.repository.TeacherRepository;
import com.br.intellecti.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Pattern;

@Service
public class AuthService {

    /** Mínimo de 8 caracteres e pelo menos um caractere especial (não alfanumérico). */
    static final int PASSWORD_MIN_LENGTH = 8;
    private static final Pattern SPECIAL_CHARACTER = Pattern.compile("[^a-zA-Z0-9]");

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TeacherRepository teacherRepository;
    private final StudentService studentService;

    public AuthService(AuthenticationManager authenticationManager, TokenService tokenService,
                       StudentRepository studentRepository, UserRepository userRepository,
                       PasswordEncoder passwordEncoder, TeacherRepository teacherRepository,
                       StudentService studentService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.teacherRepository = teacherRepository;
        this.studentService = studentService;
    }

    public LoginResponse login(LoginRequest loginRequest) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.username().trim(),
                        loginRequest.password()
                )
        );
        User user = (User) authentication.getPrincipal();
        String token = tokenService.generateToken(user);
        if (user.getRole() == Role.ROLE_STUDENT) {
            studentService.updateStudentStreak(user.getUsername());
        }
        return new LoginResponse(user.getUsername(), token, user.getRole().name());
    }

    @Transactional
    public StudentResponseDTO registerStudent(StudentRequestDTO dto) {
        User user = createUser(dto.username(), dto.email(), dto.password(), Role.ROLE_STUDENT);

        Student student = new Student();
        student.setFirstName(dto.firstName().trim());
        student.setLastName(dto.lastName().trim());
        student.setUser(user);
        studentRepository.save(student);

        return new StudentResponseDTO(user.getUsername(), user.getEmail());
    }

    @Transactional
    public TeacherResponseDTO registerTeacher(TeacherRequestDTO dto) {
        User user = createUser(dto.username(), dto.email(), dto.password(), Role.ROLE_TEACHER);

        Teacher teacher = new Teacher();
        teacher.setUser(user);
        teacherRepository.save(teacher);

        return new TeacherResponseDTO(user.getUsername(), user.getEmail());
    }

    private User createUser(String rawUsername, String rawEmail, String password, Role role) {
        String username = rawUsername.trim();
        String email = rawEmail.trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Este e-mail já está cadastrado.");
        }
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new ConflictException("Este nome de usuário já está em uso.");
        }
        validatePassword(password);

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        return userRepository.save(user);
    }

    static void validatePassword(String password) {
        if (password == null || password.length() < PASSWORD_MIN_LENGTH
                || !SPECIAL_CHARACTER.matcher(password).find()) {
            throw new BadRequestException(
                    "A senha deve ter no mínimo 8 caracteres e pelo menos um caractere especial.");
        }
    }
}
