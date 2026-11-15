package com.example.userservice.service;

import com.example.userservice.dao.UserDao;
import com.example.userservice.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserDao userDao; // Создаем фейковый DAO

    @InjectMocks
    private UserServiceImpl userService; // Внедряем фейковый DAO в сервис

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("John", "john@test.com", 25);
        testUser.setId(1L);
    }

    @Test
    void createUser_shouldSaveAndReturnUser() {
        when(userDao.save(any(User.class))).thenReturn(testUser);

        User result = userService.createUser("John", "john@test.com", 25);

        assertThat(result).isEqualTo(testUser);
        verify(userDao, times(1)).save(any(User.class));
    }

    @Test
    void createUser_shouldThrowExceptionOnInvalidEmail() {
        assertThatThrownBy(() -> userService.createUser("John", "invalid-email", 25))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid email");

        verify(userDao, never()).save(any());
    }

    @Test
    void getUserById_shouldReturnUser() {
        when(userDao.findById(1L)).thenReturn(Optional.of(testUser));

        Optional<User> result = userService.getUserById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("John");
    }

    @Test
    void deleteUser_shouldCallDao() {
        userService.deleteUser(1L);
        verify(userDao, times(1)).deleteById(1L);
    }
}