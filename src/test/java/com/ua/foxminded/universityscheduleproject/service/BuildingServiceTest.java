package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.BuildingRepository;
import com.ua.foxminded.universityscheduleproject.mapper.BuildingMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.BuildingDto;
import com.ua.foxminded.universityscheduleproject.model.entity.BuildingEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.RoomEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BuildingServiceTest {

    @Mock
    BuildingRepository repository;

    BuildingMapper buildingMapper = new BuildingMapper();

    BuildingService service;

    @BeforeEach
    void setUp() {
        service = new BuildingService(repository, buildingMapper);
    }

    @Test
    void shouldCreateNewBuilding_whenValidDataProvided() {
        Long id = 1L;
        String name = "test name";
        String address = "test address";
        BuildingEntity entity = new BuildingEntity(id, name, address);
        when(repository.saveAndFlush(any(BuildingEntity.class))).thenReturn(entity);
        BuildingDto dto = service.save(name, address);
        assertEquals(entity.getId(), dto.getId());
        assertEquals(entity.getName(), dto.getName());

        verify(repository).saveAndFlush(any(BuildingEntity.class));
    }

    @Test
    void shouldThrowServiceException_whenBlankNameProvided() {
        String address = "test address";
        String blankName = "";
        assertThrows(ServiceException.class, () -> service.save(blankName, address));

        verifyNoInteractions(repository);
    }

    @Test
    void shouldThrowServiceException_whenBlankAddressProvided() {
        String blankAddress = "";
        String name = "test name";
        assertThrows(ServiceException.class, () -> service.save(name, blankAddress));

        verifyNoInteractions(repository);
    }

    @Test
    void shouldThrowServiceException_whenDataBaseThrowException() {
        String name = "test name";
        String address = "test address";
        when(repository.saveAndFlush(any(BuildingEntity.class))).thenThrow(DataIntegrityViolationException.class);
        assertThrows(ServiceException.class, () -> service.save(name, address));

        verify(repository).saveAndFlush(any(BuildingEntity.class));
    }

    @Test
    void shouldFindById_whenValidDataProvided() {
        Long id = 1L;
        String name = "test name";
        String address = "test address";
        BuildingEntity entity = new BuildingEntity(id, name, address);
        when(repository.findById(any(Long.class))).thenReturn(Optional.of(entity));
        BuildingDto dto = service.findById(id);
        assertEquals(entity.getId(), dto.getId());
        assertEquals(entity.getName(), dto.getName());

        verify(repository).findById(any(Long.class));
    }

    @Test
    void shouldThrowServiceException_whenProvidedIdIsNull() {
        Long nullId = null;
        assertThrows(ServiceException.class, () -> service.findById(nullId));

        verifyNoInteractions(repository);
    }

    @Test
    void shouldThrowServiceException_whenProvidedIdIsMinus() {
        Long wrongId = -34L;
        assertThrows(ServiceException.class, () -> service.findById(wrongId));

        verifyNoInteractions(repository);
    }

    @Test
    void findById_shouldThrowServiceException_whenReturnEmptyOptional() {
        Long id = 35L;
        when(repository.findById(any(Long.class))).thenReturn(Optional.empty());
        assertThrows(ServiceException.class, () -> service.findById(id));

        verify(repository).findById(any(Long.class));
    }

    @Test
    void shouldThrowServiceException_whenProvidedNameIsBlank() {
        String blankName = "";
        assertThrows(ServiceException.class, () -> service.findByName(blankName));

        verifyNoInteractions(repository);
    }

    @Test
    void shouldFindByName_whenValidDataProvided() {
        Long id = 1L;
        String name = "test name";
        String address = "test address";
        BuildingEntity entity = new BuildingEntity(id, name, address);
        when(repository.findByName(any(String.class))).thenReturn(Optional.of(entity));
        BuildingDto dto = service.findByName(name);
        assertEquals(entity.getId(), dto.getId());
        assertEquals(entity.getName(), dto.getName());

        verify(repository).findByName(any(String.class));
    }

    @Test
    void findByName_shouldThrowServiceException_whenReturnEmptyOptional() {
        String name = "test name";
        when(repository.findByName(any(String.class))).thenReturn(Optional.empty());
        assertThrows(ServiceException.class, () -> service.findByName(name));

        verify(repository).findByName(any(String.class));
    }

    @Test
    void findByNameWithRooms_shouldThrowServiceException_whenProvidedNameIsBlank() {
        String blankName = "";
        assertThrows(ServiceException.class, () -> service.findByNameWithRooms(blankName));

        verifyNoInteractions(repository);
    }

    @Test
    void findByNameWithRooms_shouldFindByName_whenValidDataProvided() {
        Long id = 1L;
        String name = "test name";
        String address = "test address";
        RoomEntity roomEntity = new RoomEntity(10L, 12L);
        BuildingEntity entity = new BuildingEntity(id, name, address);
        entity.getRooms().add(roomEntity);
        when(repository.findByNameWithRooms(any(String.class))).thenReturn(Optional.of(entity));
        BuildingDto dto = service.findByNameWithRooms(name);
        assertEquals(entity.getId(), dto.getId());
        assertEquals(entity.getName(), dto.getName());

        verify(repository).findByNameWithRooms(any(String.class));
    }

    @Test
    void findByNameWithRooms_shouldThrowServiceException_whenReturnEmptyOptional() {
        String name = "test name";
        when(repository.findByNameWithRooms(any(String.class))).thenReturn(Optional.empty());
        assertThrows(ServiceException.class, () -> service.findByNameWithRooms(name));

        verify(repository).findByNameWithRooms(any(String.class));
    }

    @Test
    void shouldUpdateName_whenValidDataProvided() {
        Long id = 1L;
        String name = "test name";
        String newName = "new test name";
        String address = "test address";
        BuildingEntity entity = new BuildingEntity(id, name, address);
        when(repository.findById(any(Long.class))).thenReturn(Optional.of(entity));
        BuildingDto dto = service.updateName(id, newName);
        assertEquals(entity.getId(), dto.getId());
        assertEquals(newName, dto.getName());

        verify(repository).findById(any(Long.class));
        verify(repository).flush();
    }

    @Test
    void updateName_shouldThrowServiceException_whenDataBaseThrowException() {
        Long id = 1L;
        String name = "test name";
        String newName = "new test name";
        String address = "test address";
        BuildingEntity entity = new BuildingEntity(id, name, address);
        when(repository.findById(any(Long.class))).thenReturn(Optional.of(entity));
        doThrow( new DataIntegrityViolationException("db error")).when(repository).flush();
        assertThrows(ServiceException.class, () -> service.updateName(id, newName));

        verify(repository).findById(any(Long.class));
        verify(repository).flush();
    }

    @Test
    void shouldUpdateAddress_whenValidDataProvided() {
        Long id = 1L;
        String name = "test name";
        String newAddress = "new test address";
        String address = "test address";
        BuildingEntity entity = new BuildingEntity(id, name, address);
        when(repository.findById(any(Long.class))).thenReturn(Optional.of(entity));
        BuildingDto dto = service.updateAddress(id, newAddress);
        assertEquals(entity.getId(), dto.getId());
        assertEquals(newAddress, dto.getAddress());

        verify(repository).findById(any(Long.class));
        verify(repository).flush();
    }

    @Test
    void updateAddress_shouldThrowServiceException_whenDataBAseThrowException() {
        Long id = 1L;
        String name = "test name";
        String newAddress = "new test address";
        String address = "test address";
        BuildingEntity entity = new BuildingEntity(id, name, address);
        when(repository.findById(any(Long.class))).thenReturn(Optional.of(entity));
        doThrow(new DataIntegrityViolationException("db error")).when(repository).flush();
        assertThrows(ServiceException.class, () -> service.updateAddress(id, newAddress));

        verify(repository).findById(any(Long.class));
        verify(repository).flush();
    }

    @Test
    void shouldDeleteBuilding_whenValidDataProvided() {

        Long id = 1L;
        String name = "test name";
        String address = "test address";

        BuildingEntity entity = new BuildingEntity(id, name, address);

        when(repository.findById(id)).thenReturn(Optional.of(entity));

        service.remove(id);

        verify(repository).findById(id);
        verify(repository).delete(entity);
        verify(repository).flush();
    }

    @Test
    void shouldThrowServiceException_whenDatabaseThrowException() {

        Long id = 1L;
        String name = "test name";
        String address = "test address";

        BuildingEntity entity = new BuildingEntity(id, name, address);

        when(repository.findById(id)).thenReturn(Optional.of(entity));
        doThrow(DataIntegrityViolationException.class).when(repository).delete(any(BuildingEntity.class));
        assertThrows(ServiceException.class, () -> service.remove(id));

        verify(repository).findById(id);
        verify(repository).delete(entity);
        verifyNoMoreInteractions(repository);
    }
}
