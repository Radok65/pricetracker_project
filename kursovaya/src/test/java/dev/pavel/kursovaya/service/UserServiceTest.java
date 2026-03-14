package dev.pavel.kursovaya.service;

import dev.pavel.kursovaya.entity.User;
import dev.pavel.kursovaya.repository.UserRepository;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("Успешная регистрация нового пользователя")
    void registerUser_whenEmailIsUnique_shouldSaveAndReturnUser() throws Exception {
        User userToRegister = new User();
        userToRegister.setEmail("new@example.com");
        userToRegister.setPassword("password123");
        userToRegister.setName("New User");

        String hashedPassword = "hashedPassword123";
        ObjectId generatedId = new ObjectId();

        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn(hashedPassword);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User userArg = invocation.getArgument(0);
            userArg.setId(generatedId);
            userArg.setPassword(hashedPassword);
            if (userArg.getRole() == null) { userArg.setRole("USER"); }
            return userArg;
        });

        User registeredUser = userService.registerUser(userToRegister);

        assertThat(registeredUser).isNotNull();
        assertThat(registeredUser.getId()).isEqualTo(generatedId);
        assertThat(registeredUser.getEmail()).isEqualTo("new@example.com");
        assertThat(registeredUser.getName()).isEqualTo("New User");
        assertThat(registeredUser.getPassword()).isEqualTo(hashedPassword);
        assertThat(registeredUser.getRole()).isEqualTo("USER");

        verify(userRepository, times(1)).findByEmail("new@example.com");
        verify(passwordEncoder, times(1)).encode("password123");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Ошибка регистрации, если email уже занят")
    void registerUser_whenEmailExists_shouldThrowException() {
        User existingUser = new User();
        existingUser.setId(new ObjectId());
        existingUser.setEmail("existing@example.com");

        User userToRegister = new User();
        userToRegister.setEmail("existing@example.com");
        userToRegister.setPassword("password123");
        userToRegister.setName("Another User");

        when(userRepository.findByEmail("existing@example.com")).thenReturn(Optional.of(existingUser));

        Exception exception = assertThrows(Exception.class, () -> {
            userService.registerUser(userToRegister);
        });

        assertThat(exception.getMessage()).isEqualTo("Email existing@example.com уже используется.");

        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
}