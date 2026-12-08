package com.ua.foxminded.universityscheduleproject.security;

import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.UserRepository;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import com.ua.foxminded.universityscheduleproject.model.enums.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CustomUserDetailsServiceTest {

    @Mock
    UserRepository repository;

    @InjectMocks
    CustomUserDetailsService service;

    @Test
    void shouldLoadUserDetails_WhenValidUsernameProvided() {
        String username = "testUsername";
        String password = "testPass";
        String firstName = "testFirstName";
        String lastName = "testLastname";
        Role role = Role.TEACHER;

        UserEntity requestedEntity = new UserEntity(firstName, lastName, username, password, role);
        when(repository.findByLogin(username)).thenReturn(Optional.of(requestedEntity));

        UserDetails requestedUser = service.loadUserByUsername(username);
        assertEquals(requestedEntity.getLogin(), requestedUser.getUsername());
        assertEquals(requestedEntity.getPassword(), requestedUser.getPassword());
        assertTrue(requestedUser.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_TEACHER")));
    }

    @Test
    void shouldLoadUserDetails_WhenInvalidUsernameProvided() {
        String username = "testUsername";

        when(repository.findByLogin(username)).thenReturn(Optional.empty());

       assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername(username));
    }
}
