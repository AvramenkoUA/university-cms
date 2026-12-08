package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.AdminRoleChangingException;
import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.exceptions.UserAlreadyHasRoleException;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.UserRepository;
import com.ua.foxminded.universityscheduleproject.mapper.UserMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.UserDto;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import com.ua.foxminded.universityscheduleproject.model.enums.Role;
import com.ua.foxminded.universityscheduleproject.util.ServiceValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    private UserEntity findByIdInner(Long id) {
        ServiceValidator.requirePositiveId(id, "User id must not be blank or null");
        UserEntity entity = userRepository.findById(id).orElseThrow(() ->
            new ServiceException("User not found"));
        log.info("requested user found successfully");
        return entity;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<UserDto> findAll() {
        try {
            return userRepository.findAll().stream().map(userMapper::map).toList();
        } catch (DataAccessException e) {
            throw new ServiceException("Users not loaded ", e);
        }
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public UserDto changeRole(Long userId, Role role) {
        UserEntity requestedUser = findByIdInner(userId);
        if (requestedUser.getRole() == role) throw new UserAlreadyHasRoleException("User already has requested role");
        if (requestedUser.getRole() == (Role.ADMIN))
            throw new AdminRoleChangingException("Admin role can not be changed");
        requestedUser.setRole(role);
        try {
            userRepository.flush();
            log.info("Users role updated successfully");
            return userMapper.map(requestedUser);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Users role not updated due to database error", e);
        }
    }
}
