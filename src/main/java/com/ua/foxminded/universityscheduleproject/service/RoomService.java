package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.mapper.BuildingMapper;
import com.ua.foxminded.universityscheduleproject.util.ServiceValidator;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.BuildingRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.RoomRepository;
import com.ua.foxminded.universityscheduleproject.mapper.RoomMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.RoomDto;
import com.ua.foxminded.universityscheduleproject.model.entity.BuildingEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.RoomEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoomService {

    private static final Logger log = LoggerFactory.getLogger(RoomService.class);
    private final RoomMapper roomMapper;
    private final BuildingMapper buildingMapper;
    private final RoomRepository roomRepository;
    private final BuildingRepository buildingRepository;

    public RoomService(RoomRepository repository, BuildingRepository buildingRepository, RoomMapper roomMapper,
                       BuildingMapper buildingMapper) {
        this.roomRepository = repository;
        this.buildingRepository = buildingRepository;
        this.roomMapper = roomMapper;
        this.buildingMapper = buildingMapper;
    }

    @Transactional
    public RoomDto save(Long number, Long capacity, Long buildingId) {
        ServiceValidator.requirePositiveId(number, "Number of room must not be a null or minus");
        ServiceValidator.requirePositiveId(capacity, "capacity of room must not be a null or minus");
        ServiceValidator.requirePositiveId(buildingId, "building id must not be a null or minus");
        try {
            BuildingEntity buildingEntity = buildingRepository.findById(buildingId).orElseThrow(()
                -> new ServiceException("Building not found"));
            RoomEntity createdEntity = roomRepository.saveAndFlush(new RoomEntity(number, capacity, buildingEntity));
            log.info("requested room created");
            return roomMapper.map(createdEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("database error due to a new room saving ", e);
        }
    }

    @Transactional
    public List<RoomDto> allRooms() {
        try {
            return roomRepository.allRooms().stream().map(roomEntity ->
                roomMapper.mapWithBuilding(roomEntity, buildingMapper.map(roomEntity.getBuilding()))).toList();
        } catch (DataAccessException e) {
            throw new ServiceException("Rooms not loaded due to database error", e);
        }
    }

    private RoomEntity findByIdInner(Long id) {
        ServiceValidator.requirePositiveId(id, "Id must not be null or minus");
        RoomEntity requestedRoom = roomRepository.findById(id).orElseThrow(() -> new ServiceException("Room not found"));
        log.info("room with id {} found successfully", id);
        return requestedRoom;
    }

    @Transactional(readOnly = true)
    public RoomDto findById(Long id) {
        RoomEntity room = findByIdInner(id);
        return roomMapper.map(room);
    }

    @Transactional
    public RoomDto updateNumber(Long id, Long number) {
        ServiceValidator.requirePositiveId(id, "Id must not be null or minus");
        ServiceValidator.requirePositiveId(number, "number must not be null or minus");
        RoomEntity requestedRoom = findByIdInner(id);
        requestedRoom.setNumber(number);
        try {
            roomRepository.flush();
            log.info("Room number updated successfully");
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Room number not updated due to database error");
        }
        return roomMapper.map(requestedRoom);
    }

    @Transactional
    public RoomDto updateCapacity(Long id, Long capacity) {
        ServiceValidator.requirePositiveId(id, "Id must not be null or minus");
        ServiceValidator.requirePositiveId(capacity, "capacity must not be null or minus");
        RoomEntity requestedRoom = findByIdInner(id);
        requestedRoom.setCapacity(capacity);
        try {
            roomRepository.flush();
            log.info("Room capacity updated successfully");
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Room capacity not updated due to database error");
        }
        return roomMapper.map(requestedRoom);
    }

    @Transactional
    public RoomDto updateBuilding(Long roomId, Long buildingId) {
        ServiceValidator.requirePositiveId(roomId, "Id must not be null or minus");
        ServiceValidator.requirePositiveId(buildingId, "building Id must not be null or minus");
        RoomEntity requestedRoom = findByIdInner(roomId);
        BuildingEntity buildingEntity = buildingRepository.findById(buildingId).orElseThrow(()
            -> new ServiceException("Building not found"));
        requestedRoom.setBuilding(buildingEntity);
        try {
            roomRepository.flush();
            log.info("RoomBuilding updated successfully");
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("new building not updated due to database error");
        }
        return roomMapper.map(requestedRoom);
    }

    @Transactional
    public void delete(Long id) {
        RoomEntity entity = findByIdInner(id);
        try {
            roomRepository.delete(entity);
            roomRepository.flush();
            log.debug("requested room deleted successfully");
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Room not deleted due to database error");
        }
    }
}
