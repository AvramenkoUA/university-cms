package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.AdminRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.UserRepository;
import com.ua.foxminded.universityscheduleproject.mapper.AdminMapper;
import com.ua.foxminded.universityscheduleproject.mapper.UserMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.AdminDto;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.AdminEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import com.ua.foxminded.universityscheduleproject.util.ServiceValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final AdminMapper adminMapper;
    private final UserMapper userMapper;
    private static final Logger log = LoggerFactory.getLogger(AdminService.class);

    public AdminService(AdminRepository adminRepository, UserRepository userRepository, AdminMapper mapper,
                        UserMapper userMapper) {
        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
        this.adminMapper = mapper;
        this.userMapper = userMapper;
    }

    @Transactional
    public AdminDto create(String firstName, String lastName, String login, String password) {
        ServiceValidator.requireValidString(firstName, "First name must not be a blank");
        ServiceValidator.requireValidString(lastName, "Last name must not be a blank");
        ServiceValidator.requireValidString(login, "Login must not be a blank");
        ServiceValidator.requireValidString(password, "Password must not be a blank");
        if (userRepository.existsByLogin(login)) {
            throw new ServiceException("Admin with the same login already exists");
        }
        try {
            UserEntity user = userRepository.saveAndFlush(new UserEntity(firstName, lastName, login, password));
            log.info("new user created successfully");
            AdminEntity newAdmin = adminRepository.saveAndFlush(new AdminEntity(user));
            log.info("new admin created successfully");
            return adminMapper.map(newAdmin);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error due to creating new admin", e);
        }
    }

    public List<AdminDto> allAdmins() {
        try {
            return adminRepository.allAdmins().stream().map(adminEntity ->
                adminMapper.mapWIthUser(adminEntity, userMapper.map(adminEntity.getUser()))).toList();
        } catch (DataAccessException e) {
            throw new ServiceException("Admins not loaded due to database error", e);
        }
    }

    private AdminEntity findByIdInner(Long id) {
        ServiceValidator.requirePositiveId(id, "admin id must not be blank or null");
        AdminEntity entity = adminRepository.findById(id).orElseThrow(() ->
            new ServiceException("admin not found"));
        log.info("requested admin found successfully");
        return entity;
    }

    private AdminEntity findByIdInnerWithUser(Long id) {
        ServiceValidator.requirePositiveId(id, "Admin id must not be blank or null");
        AdminEntity entity = adminRepository.findWIthUsersFields(id).orElseThrow(() ->
            new ServiceException("Admin not found"));
        log.info("requested admin found successfully");
        return entity;
    }

    @Transactional(readOnly = true)
    public AdminDto findById(Long id) {
        return adminMapper.map(findByIdInnerWithUser(id));
    }

    @Transactional
    public AdminDto updateFirstName(Long id, String firstName) {
        ServiceValidator.requireValidString(firstName, "Admin name must not be blank");
        AdminEntity adminEntity = findByIdInnerWithUser(id);
        adminEntity.getUser().setFirstName(firstName);
        try {
            adminRepository.flush();
            log.debug("Admin name updated successfully");
            return adminMapper.map(adminEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Admin name not updated due to a database exception", e);
        }
    }

    @Transactional
    public AdminDto updateLastName(Long id, String lastName) {
        ServiceValidator.requireValidString(lastName, "last name must not be a blank");
        AdminEntity requestedEntity = findByIdInnerWithUser(id);
        requestedEntity.getUser().setLastName(lastName);
        try {
            adminRepository.flush();
            log.info("last name updated successfully");
            return adminMapper.map(requestedEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error due to updating admin last name", e);
        }
    }

    @Transactional
    public void delete(Long id) {
        try {
            adminRepository.delete(findByIdInner(id));
            adminRepository.flush();
            log.info("Admin deleted successfully");
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Admin not deleted due to a database exception", e);
        }
    }
}
