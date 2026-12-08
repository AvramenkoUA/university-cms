package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.util.ServiceValidator;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.BuildingRepository;
import com.ua.foxminded.universityscheduleproject.mapper.BuildingMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.BuildingDto;
import com.ua.foxminded.universityscheduleproject.model.entity.BuildingEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BuildingService {

    private static final Logger log = LoggerFactory.getLogger(BuildingService.class);
    private final BuildingRepository repository;
    private final BuildingMapper mapper;

    public BuildingService(BuildingRepository repository, BuildingMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public BuildingDto save(String name, String address) {
        ServiceValidator.requireValidString(name, "Name must not be Blank");
        ServiceValidator.requireValidString(address, "Address must not be Blank");
        if (repository.existsByName(name)) {
            throw new ServiceException("Building with the same name already exists");
        }
        try {
            BuildingEntity newBuilding = repository.saveAndFlush(new BuildingEntity(name, address));
            log.info("new building saved successfully");
            return mapper.map(newBuilding);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Building could not be created", e);
        }
    }

    @Transactional
    public List<BuildingDto> allBuildings() {
        try {
            return repository.findAll().stream().map(mapper::map).toList();
        } catch (DataAccessException e) {
            throw new ServiceException("Buildings not loaded due to database error", e);
        }
    }

    private BuildingEntity findByIdInner(Long id) {
        ServiceValidator.requirePositiveId(id, "Id must be positive");
        BuildingEntity buildingEntity = repository.findById(id).orElseThrow(() -> new ServiceException("Building not found"));
        log.info("requested building found successfully");
        return buildingEntity;
    }

    @Transactional(readOnly = true)
    public BuildingDto findById(Long id) {
        BuildingEntity buildingEntity = findByIdInner(id);
        return mapper.map(buildingEntity);
    }

    @Transactional(readOnly = true)
    public BuildingDto findByName(String name) {
        ServiceValidator.requireValidString(name, "name must not be blank");
        if (repository.existsByName(name)) {
            throw new ServiceException("Faculty with the same name already exists");
        }
        BuildingEntity buildingEntity = repository.findByName(name).orElseThrow(() -> new ServiceException("Building not found"));
        log.info("requested building found successfully");
        return mapper.map(buildingEntity);
    }

    @Transactional(readOnly = true)
    public BuildingDto findByNameWithRooms(String name) {
        ServiceValidator.requireValidString(name, "name must not be blank");
        BuildingEntity buildingEntity = repository.findByNameWithRooms(name).orElseThrow(() -> new ServiceException("Building not found"));
        log.info("requested building found successfully");
        return mapper.map(buildingEntity);
    }

    @Transactional
    public BuildingDto updateName(Long id, String name) {
        ServiceValidator.requireValidString(name, "name must not be blank");
        BuildingEntity buildingEntity = findByIdInner(id);
        buildingEntity.setName(name);
        try {
            repository.flush();
            log.info("requested Building updated");
            return mapper.map(buildingEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Building could not be updated", e);
        }
    }

    @Transactional
    public BuildingDto updateAddress(Long id, String address) {
        ServiceValidator.requireValidString(address, "address must not be blank");
        BuildingEntity buildingEntity = findByIdInner(id);
        buildingEntity.setAddress(address);
        try {
            repository.flush();
            log.info("Building address updated");
            return mapper.map(buildingEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Building could not be updated", e);
        }
    }

    @Transactional
    public void remove(Long id) {
        BuildingEntity building = findByIdInner(id);
        try {
            repository.delete(building);
            repository.flush();
            log.info("requested building deleted successfully");
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Building could not be deleted", e);
        }
    }
}
