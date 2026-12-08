package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.AdminRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.UserRepository;
import com.ua.foxminded.universityscheduleproject.mapper.AdminMapper;
import com.ua.foxminded.universityscheduleproject.mapper.UserMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.AdminDto;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.AdminEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private AdminRepository adminRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AdminMapper mapper;

    @Mock
    private UserMapper user;

    private AdminService service;

    @BeforeEach
    void setUp() {
        service = new AdminService(adminRepository, userRepository, mapper, user);
    }

    @Test
    void shouldCreateAdmin_whenValidDataProvided() {
        String firstName = "John";
        String lastName = "Smith";
        String login = "john";
        String password = "password";

        UserEntity user = mock(UserEntity.class);
        AdminEntity admin = mock(AdminEntity.class);
        AdminDto dto = mock(AdminDto.class);

        when(userRepository.existsByLogin(login)).thenReturn(false);
        when(userRepository.saveAndFlush(any(UserEntity.class))).thenReturn(user);
        when(adminRepository.saveAndFlush(any(AdminEntity.class))).thenReturn(admin);
        when(mapper.map(admin)).thenReturn(dto);

        AdminDto result = service.create(firstName, lastName, login, password);

        assertSame(dto, result);

        verify(userRepository).existsByLogin(login);
        verify(userRepository).saveAndFlush(any(UserEntity.class));
        verify(adminRepository).saveAndFlush(any(AdminEntity.class));
        verify(mapper).map(admin);
    }

    @Test
    void shouldThrowServiceException_whenAdminWithLoginAlreadyExists() {
        String login = "john";

        when(userRepository.existsByLogin(login)).thenReturn(true);

        assertThrows(
            ServiceException.class,
            () -> service.create("John", "Smith", login, "password")
        );

        verify(userRepository).existsByLogin(login);
        verify(userRepository, never()).saveAndFlush(any());
        verify(adminRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringCreate() {
        String login = "john";

        when(userRepository.existsByLogin(login)).thenReturn(false);
        when(userRepository.saveAndFlush(any(UserEntity.class)))
            .thenThrow(new DataIntegrityViolationException("DB error"));

        assertThrows(
            ServiceException.class,
            () -> service.create("John", "Smith", login, "password")
        );

        verify(userRepository).existsByLogin(login);
        verify(userRepository).saveAndFlush(any(UserEntity.class));
        verify(adminRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldReturnAdmin_whenAdminExists() {
        Long id = 1L;

        AdminEntity admin = mock(AdminEntity.class);
        AdminDto dto = mock(AdminDto.class);

        when(adminRepository.findWIthUsersFields(id))
            .thenReturn(Optional.of(admin));
        when(mapper.map(admin)).thenReturn(dto);

        AdminDto result = service.findById(id);

        assertSame(dto, result);

        verify(adminRepository).findWIthUsersFields(id);
        verify(mapper).map(admin);
    }

    @Test
    void shouldThrowServiceException_whenAdminDoesNotExist() {
        Long id = 1L;

        when(adminRepository.findWIthUsersFields(id))
            .thenReturn(Optional.empty());

        assertThrows(
            ServiceException.class,
            () -> service.findById(id)
        );

        verify(adminRepository).findWIthUsersFields(id);
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldUpdateFirstName_whenValidDataProvided() {
        Long id = 1L;
        String newFirstName = "Andrew";

        UserEntity user = mock(UserEntity.class);
        AdminEntity admin = mock(AdminEntity.class);
        AdminDto dto = mock(AdminDto.class);

        when(adminRepository.findWIthUsersFields(id))
            .thenReturn(Optional.of(admin));
        when(admin.getUser()).thenReturn(user);
        when(mapper.map(admin)).thenReturn(dto);

        AdminDto result = service.updateFirstName(id, newFirstName);

        assertSame(dto, result);

        verify(adminRepository).findWIthUsersFields(id);
        verify(user).setFirstName(newFirstName);
        verify(adminRepository).flush();
        verify(mapper).map(admin);
    }

    @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringFirstNameUpdate() {
        Long id = 1L;

        UserEntity user = mock(UserEntity.class);
        AdminEntity admin = mock(AdminEntity.class);

        when(adminRepository.findWIthUsersFields(id))
            .thenReturn(Optional.of(admin));
        when(admin.getUser()).thenReturn(user);

        doThrow(new DataIntegrityViolationException("DB error"))
            .when(adminRepository)
            .flush();

        assertThrows(
            ServiceException.class,
            () -> service.updateFirstName(id, "Andrew")
        );

        verify(user).setFirstName("Andrew");
        verify(adminRepository).flush();
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldUpdateLastName_whenValidDataProvided() {
        Long id = 1L;
        String newLastName = "Brown";

        UserEntity user = mock(UserEntity.class);
        AdminEntity admin = mock(AdminEntity.class);
        AdminDto dto = mock(AdminDto.class);

        when(adminRepository.findWIthUsersFields(id))
            .thenReturn(Optional.of(admin));
        when(admin.getUser()).thenReturn(user);
        when(mapper.map(admin)).thenReturn(dto);

        AdminDto result = service.updateLastName(id, newLastName);

        assertSame(dto, result);

        verify(adminRepository).findWIthUsersFields(id);
        verify(user).setLastName(newLastName);
        verify(adminRepository).flush();
        verify(mapper).map(admin);
    }

    @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringLastNameUpdate() {
        Long id = 1L;

        UserEntity user = mock(UserEntity.class);
        AdminEntity admin = mock(AdminEntity.class);

        when(adminRepository.findWIthUsersFields(id))
            .thenReturn(Optional.of(admin));
        when(admin.getUser()).thenReturn(user);

        doThrow(new DataIntegrityViolationException("DB error"))
            .when(adminRepository)
            .flush();

        assertThrows(
            ServiceException.class,
            () -> service.updateLastName(id, "Brown")
        );

        verify(user).setLastName("Brown");
        verify(adminRepository).flush();
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldDeleteAdmin_whenAdminExists() {
        Long id = 1L;

        AdminEntity admin = mock(AdminEntity.class);

        when(adminRepository.findById(id))
            .thenReturn(Optional.of(admin));

        service.delete(id);

        verify(adminRepository).findById(id);
        verify(adminRepository).delete(admin);
        verify(adminRepository).flush();
    }

    @Test
    void shouldThrowServiceException_whenAdminDoesNotExistDuringDelete() {
        Long id = 1L;

        when(adminRepository.findById(id))
            .thenReturn(Optional.empty());

        assertThrows(
            ServiceException.class,
            () -> service.delete(id)
        );

        verify(adminRepository).findById(id);
        verify(adminRepository, never()).delete(any());
        verify(adminRepository, never()).flush();
    }

    @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringDelete() {
        Long id = 1L;

        AdminEntity admin = mock(AdminEntity.class);

        when(adminRepository.findById(id))
            .thenReturn(Optional.of(admin));

        doThrow(new DataIntegrityViolationException("DB error"))
            .when(adminRepository)
            .flush();

        assertThrows(
            ServiceException.class,
            () -> service.delete(id)
        );

        verify(adminRepository).delete(admin);
        verify(adminRepository).flush();
    }
}
