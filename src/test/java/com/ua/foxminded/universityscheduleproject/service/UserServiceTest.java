package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.UserRepository;
import com.ua.foxminded.universityscheduleproject.mapper.UserMapper;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import com.ua.foxminded.universityscheduleproject.model.enums.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    UserRepository repository;

    @Mock
    UserMapper mapper;

    @InjectMocks
    UserService userService;

    @Test
    void shouldChangeRoleById_whenValidDataProvided() {
        Long userId = 1L;
        String firstName = "test name";
        String lastName = "test last name";
        String login = "test login";
        String password = "test password";
        Role role = Role.STUDENT;
        Role newRole = Role.TEACHER;

        UserEntity requestedUser = new UserEntity(
            userId,
            firstName,
            lastName,
            login,
            password,
            role
        );

        when(repository.findById(userId))
            .thenReturn(Optional.of(requestedUser));

        assertEquals(role, requestedUser.getRole());

        userService.changeRole(userId, newRole);

        assertEquals(newRole, requestedUser.getRole());

        verify(repository).findById(userId);
        verify(repository).flush();
    }

    @Test
    void shouldThrowServiceException_whenUserAlreadyHasRequestedRole() {
        Long userId = 1L;
        Role role = Role.STUDENT;

        UserEntity requestedUser = new UserEntity(
            userId,
            "test name",
            "test last name",
            "test login",
            "test password",
            role
        );

        when(repository.findById(userId))
            .thenReturn(Optional.of(requestedUser));

        assertThrows(
            ServiceException.class,
            () -> userService.changeRole(userId, role)
        );

        verify(repository).findById(userId);
        verify(repository, never()).flush();
    }

    @Test
    void shouldThrowServiceException_whenUserIdIsNotPositive() {
        Long userId = 0L;
        Role newRole = Role.TEACHER;

        assertThrows(
            ServiceException.class,
            () -> userService.changeRole(userId, newRole)
        );

        verify(repository, never()).findById(anyLong());
        verify(repository, never()).flush();
    }

    @Test
    void shouldThrowServiceException_whenUserNotFound() {
        Long userId = 1L;
        Role newRole = Role.TEACHER;

        when(repository.findById(userId))
            .thenReturn(Optional.empty());

        assertThrows(
            ServiceException.class,
            () -> userService.changeRole(userId, newRole)
        );

        verify(repository).findById(userId);
        verify(repository, never()).flush();
    }

    @Test
    void shouldThrowServiceException_whenDatabaseExceptionOccurs() {
        Long userId = 1L;

        UserEntity requestedUser = new UserEntity(
            userId,
            "test name",
            "test last name",
            "test login",
            "test password",
            Role.STUDENT
        );

        when(repository.findById(userId))
            .thenReturn(Optional.of(requestedUser));

        doThrow(DataIntegrityViolationException.class)
            .when(repository)
            .flush();

        assertThrows(
            ServiceException.class,
            () -> userService.changeRole(userId, Role.TEACHER)
        );

        verify(repository).findById(userId);
        verify(repository).flush();
    }
}
