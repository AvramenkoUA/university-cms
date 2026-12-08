package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.BuildingRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.RoomRepository;
import com.ua.foxminded.universityscheduleproject.mapper.BuildingMapper;
import com.ua.foxminded.universityscheduleproject.mapper.RoomMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.RoomDto;
import com.ua.foxminded.universityscheduleproject.model.entity.BuildingEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.RoomEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RoomServiceTest {

    RoomMapper mapper = new RoomMapper();
    BuildingMapper buildingMapper = new BuildingMapper();

    @Mock
    RoomRepository roomRepository;

    @Mock
    BuildingRepository buildingRepository;

    @InjectMocks
    RoomService service;

    @BeforeEach
    void setUp() {
        service = new RoomService(roomRepository, buildingRepository, mapper, buildingMapper);
    }

    @Test
    void shouldCreateNewRoom_whenValidDataProvided() {
        Long roomId = 1L;
        Long roomNumber = 1L;
        Long roomCapacity = 5L;
        Long buildingId = 1L;
        String buildingName = "test name";
        String buildingAddress = "test address";
        BuildingEntity buildingEntity = new BuildingEntity(buildingId, buildingName, buildingAddress);
        RoomEntity roomEntity = new RoomEntity(roomId, roomNumber, roomCapacity, buildingEntity);

        when(roomRepository.saveAndFlush(any(RoomEntity.class))).thenReturn(roomEntity);
        when(buildingRepository.findById(buildingId)).thenReturn(Optional.of(buildingEntity));

        RoomDto dto = service.save(roomNumber, roomCapacity, buildingId);
        assertEquals(roomEntity.getId(), dto.getId());
        assertEquals(roomEntity.getNumber(), dto.getNumber());
        assertEquals(roomEntity.getCapacity(), dto.getCapacity());

        verify(roomRepository).saveAndFlush(any(RoomEntity.class));
        verify(buildingRepository).findById(buildingId);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -34})
    void shouldThrowServiceException_whenNewRoomNumberIsInvalid(Long roomNumber) {
        Long roomCapacity = 5L;
        Long buildingId = 1L;

        assertThrows(ServiceException.class, () -> service.save(roomNumber, roomCapacity, buildingId));

        verifyNoInteractions(roomRepository);
        verifyNoInteractions(buildingRepository);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -34})
    void shouldThrowServiceException_whenNewRoomCapacityIsInvalid(Long roomCapacity) {
        Long roomNumber = 1L;
        Long buildingId = 1L;

        assertThrows(ServiceException.class, () -> service.save(roomNumber, roomCapacity, buildingId));

        verifyNoInteractions(roomRepository);
        verifyNoInteractions(buildingRepository);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -34})
    void shouldThrowServiceException_whenNewBuildingIdIsInvalid(Long buildingId) {
        Long roomNumber = 1L;
        Long roomCapacity = 1L;

        assertThrows(ServiceException.class, () -> service.save(roomNumber, roomCapacity, buildingId));

        verifyNoInteractions(roomRepository);
        verifyNoInteractions(buildingRepository);
    }

    @Test
    void shouldThrowServiceException_whenBuildingNotFound() {
        Long roomNumber = 2L;
        Long roomCapacity = 5L;
        Long buildingId = 1L;

        when(buildingRepository.findById(buildingId)).thenThrow(DataIntegrityViolationException.class);

        assertThrows(ServiceException.class, () -> service.save(roomNumber, roomCapacity, buildingId));

        verifyNoInteractions(roomRepository);
        verifyNoMoreInteractions(buildingRepository);
    }

    @Test
    void shouldThrowServiceException_whenRoomRepositoryThrowException() {
        Long roomNumber = 2L;
        Long roomCapacity = 5L;
        Long buildingId = 1L;
        String buildingName = "test name";
        String buildingAddress = "test address";
        BuildingEntity buildingEntity = new BuildingEntity(buildingId, buildingName, buildingAddress);


        when(buildingRepository.findById(buildingId)).thenReturn(Optional.of(buildingEntity));
        when(roomRepository.saveAndFlush(any(RoomEntity.class))).thenThrow(DataIntegrityViolationException.class);

        assertThrows(ServiceException.class, () -> service.save(roomNumber, roomCapacity, buildingId));

        verify(buildingRepository).findById(buildingId);
        verify(roomRepository).saveAndFlush(any(RoomEntity.class));
    }

    @Test
    void shouldFindRoomById_whenValidDataProvided() {
        Long roomId = 1L;
        Long roomNumber = 2L;
        Long roomCapacity = 5L;
        Long buildingId = 3L;
        String name = "test name";
        String address = "test address";
        BuildingEntity buildingEntity = new BuildingEntity(buildingId, name, address);
        RoomEntity roomEntity = new RoomEntity(roomId, roomNumber, roomCapacity, buildingEntity);

        when(roomRepository.findById(roomId)).thenReturn(Optional.of(roomEntity));

        RoomDto dto = service.findById(roomId);

        assertEquals(roomEntity.getId(), dto.getId());
        assertEquals(roomEntity.getNumber(), dto.getNumber());
        assertEquals(roomEntity.getCapacity(), dto.getCapacity());

        verify(roomRepository).findById(roomId);
    }

    @Test
    void shouldThrowServiceException_whenProvidedIdIsNull() {
        Long nullId = null;
        assertThrows(ServiceException.class, () -> service.findById(nullId));

        verifyNoInteractions(roomRepository);
    }

    @Test
    void shouldThrowServiceException_whenProvidedIdIsMinus() {
        Long wrongId = -34L;
        assertThrows(ServiceException.class, () -> service.findById(wrongId));

        verifyNoInteractions(roomRepository);
    }

    @Test
    void findById_shouldThrowServiceException_whenReturnEmptyOptional() {
        Long id = 35L;
        when(roomRepository.findById(any(Long.class))).thenReturn(Optional.empty());
        assertThrows(ServiceException.class, () -> service.findById(id));

        verify(roomRepository).findById(any(Long.class));
    }

    @Test
    void shouldUpdateNumber_whenValidDataProvided() {
        Long roomId = 1L;
        Long roomNumber = 2L;
        Long newRoomNumber = 2L;
        Long roomCapacity = 5L;
        Long buildingId = 3L;
        String name = "test name";
        String address = "test address";
        BuildingEntity buildingEntity = new BuildingEntity(buildingId, name, address);
        RoomEntity roomEntity = new RoomEntity(roomId, roomNumber, roomCapacity, buildingEntity);

        when(roomRepository.findById(any(Long.class))).thenReturn(Optional.of(roomEntity));
        RoomDto dto = service.updateNumber(roomId, newRoomNumber);
        assertEquals(roomEntity.getId(), dto.getId());
        assertEquals(newRoomNumber, dto.getNumber());

        verify(roomRepository).findById(any(Long.class));
        verify(roomRepository).flush();
    }

    @Test
    void updateNumber_shouldThrowServiceException_whenDataBaseThrowException() {
        Long roomId = 1L;
        Long roomNumber = 2L;
        Long newRoomNumber = 2L;
        Long roomCapacity = 5L;
        Long buildingId = 3L;
        String name = "test name";
        String address = "test address";
        BuildingEntity buildingEntity = new BuildingEntity(buildingId, name, address);
        RoomEntity roomEntity = new RoomEntity(roomId, roomNumber, roomCapacity, buildingEntity);
        when(roomRepository.findById(any(Long.class))).thenReturn(Optional.of(roomEntity));
        doThrow(new DataIntegrityViolationException("DB error")).when(roomRepository).flush();
        assertThrows(ServiceException.class, () -> service.updateNumber(roomId, newRoomNumber));

        verify(roomRepository).findById(any(Long.class));
        verify(roomRepository).flush();
    }

    //
    @Test
    void shouldUpdateCapacity_whenValidDataProvided() {
        Long roomId = 1L;
        Long roomNumber = 2L;
        Long newRoomCapacity = 2L;
        Long roomCapacity = 5L;
        Long buildingId = 3L;
        String name = "test name";
        String address = "test address";
        BuildingEntity buildingEntity = new BuildingEntity(buildingId, name, address);
        RoomEntity roomEntity = new RoomEntity(roomId, roomNumber, roomCapacity, buildingEntity);
        when(roomRepository.findById(any(Long.class))).thenReturn(Optional.of(roomEntity));
        RoomDto dto = service.updateCapacity(roomId, newRoomCapacity);
        assertEquals(roomEntity.getId(), dto.getId());
        assertEquals(newRoomCapacity, dto.getCapacity());

        verify(roomRepository).findById(any(Long.class));
        verify(roomRepository).flush();
    }

    //
    @Test
    void updateAddress_shouldThrowServiceException_whenDataBAseThrowException() {
        Long roomId = 1L;
        Long roomNumber = 2L;
        Long newRoomCapacity = 2L;
        Long roomCapacity = 5L;
        Long buildingId = 3L;
        String name = "test name";
        String address = "test address";
        BuildingEntity buildingEntity = new BuildingEntity(buildingId, name, address);
        RoomEntity roomEntity = new RoomEntity(roomId, roomNumber, roomCapacity, buildingEntity);
        when(roomRepository.findById(any(Long.class))).thenReturn(Optional.of(roomEntity));
        doThrow(new DataIntegrityViolationException("DB error")).when(roomRepository).flush();
        assertThrows(ServiceException.class, () -> service.updateCapacity(roomId, newRoomCapacity));

        verify(roomRepository).findById(any(Long.class));
        verify(roomRepository).flush();
    }


    @Test
    void updateBuilding_shouldThrowServiceException_whenDataBaseThrowException() {
        Long roomId = 1L;
        Long roomNumber = 2L;
        Long roomCapacity = 5L;
        Long buildingId = 3L;
        String name = "test name";
        String address = "test address";
        Long newBuildingId = 33L;
        BuildingEntity buildingEntity = new BuildingEntity(buildingId, name, address);
        RoomEntity roomEntity = new RoomEntity(roomId, roomNumber, roomCapacity, buildingEntity);
        when(roomRepository.findById(any(Long.class))).thenReturn(Optional.of(roomEntity));
        when(buildingRepository.findById(any(Long.class))).thenReturn(Optional.of(buildingEntity));
        doThrow(new DataIntegrityViolationException("DB error")).when(roomRepository).flush();
        assertThrows(ServiceException.class, () -> service.updateBuilding(roomId, newBuildingId));

        verify(roomRepository).findById(any(Long.class));
        verify(roomRepository).flush();
    }

    @Test
    void shouldDeleteRoom_whenValidDataProvided() {
        Long roomId = 1L;
        Long roomNumber = 2L;
        Long roomCapacity = 3L;
        Long buildingId = 11L;
        String buildingName = "test name";
        String buildingAddress = "test address";
        BuildingEntity buildingEntity = new BuildingEntity(buildingId, buildingName, buildingAddress);
        RoomEntity roomEntity = new RoomEntity(roomId, roomNumber, roomCapacity, buildingEntity);

        when(roomRepository.findById(roomId)).thenReturn(Optional.of(roomEntity));

        service.delete(roomId);

        verify(roomRepository).findById(roomId);
        verify(roomRepository).delete(roomEntity);
        verify(roomRepository).flush();
    }

    @Test
    void shouldThrowServiceException_whenDatabaseThrowException() {
        Long roomId = 1L;
        Long roomNumber = 2L;
        Long roomCapacity = 3L;
        Long buildingId = 11L;
        String buildingName = "test name";
        String buildingAddress = "test address";
        BuildingEntity buildingEntity = new BuildingEntity(buildingId, buildingName, buildingAddress);
        RoomEntity roomEntity = new RoomEntity(roomId, roomNumber, roomCapacity, buildingEntity);

        when(roomRepository.findById(roomId)).thenReturn(Optional.of(roomEntity));
        doThrow(DataIntegrityViolationException.class).when(roomRepository).delete(roomEntity);
        assertThrows(ServiceException.class, () -> service.delete(roomId));

        verify(roomRepository).findById(roomId);
        verifyNoMoreInteractions(roomRepository);

    }
}
