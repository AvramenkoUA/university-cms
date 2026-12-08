package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.GroupRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.StudentRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.UserRepository;
import com.ua.foxminded.universityscheduleproject.mapper.GroupMapper;
import com.ua.foxminded.universityscheduleproject.mapper.StudentMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.GroupDto;
import com.ua.foxminded.universityscheduleproject.model.dto.StudentDto;
import com.ua.foxminded.universityscheduleproject.model.entity.FacultyEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.GroupEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.StudentEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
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
class StudentServiceTest {
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private GroupRepository groupRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private StudentMapper studentMapper;
    @Mock
    private GroupMapper groupMapper;
    @InjectMocks
    private StudentService service;

    @Test
    void shouldCreateStudent_whenValidDataProvided() {
        String firstName = "John";
        String lastName = "Smith";
        String login = "john.smith";
        String password = "password";
        Long groupId = 1L;
        FacultyEntity faculty =
            new FacultyEntity("Test faculty", "Test description");
        GroupEntity group =
            new GroupEntity(groupId, "Test group", faculty);
        UserEntity savedUser =
            new UserEntity(firstName, lastName, login, password);
        StudentEntity savedStudent =
            new StudentEntity(group, savedUser);
        GroupDto groupDto = mock(GroupDto.class);
        StudentDto expectedDto = mock(StudentDto.class);
        when(userRepository.existsByLogin(login))
            .thenReturn(false);
        when(groupRepository.findById(groupId))
            .thenReturn(Optional.of(group));
        when(userRepository.saveAndFlush(any(UserEntity.class)))
            .thenReturn(savedUser);
        when(studentRepository.saveAndFlush(any(StudentEntity.class)))
            .thenReturn(savedStudent);
        when(groupMapper.map(group))
            .thenReturn(groupDto);
        when(studentMapper.mapWithGroup(savedStudent, groupDto))
            .thenReturn(expectedDto);

       StudentDto result =
            service.create(firstName, lastName, login, password, groupId);

       assertSame(expectedDto, result);
       verify(userRepository).existsByLogin(login);
        verify(groupRepository).findById(groupId);
        verify(userRepository).saveAndFlush(any(UserEntity.class));
        verify(studentRepository).saveAndFlush(any(StudentEntity.class));
        verify(groupMapper).map(group);
        verify(studentMapper).mapWithGroup(savedStudent, groupDto);
    }

   @Test
    void shouldThrowServiceException_whenLoginAlreadyExists() {
        String login = "john.smith";
        when(userRepository.existsByLogin(login))
            .thenReturn(true);

       ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.create(
                "John",
                "Smith",
                login,
                "password",
                1L
            )
        );

       assertEquals(
            "Student with the same login already exists",
            exception.getMessage()
        );
       verify(userRepository).existsByLogin(login);
       verifyNoInteractions(
            groupRepository,
            studentRepository,
            studentMapper,
            groupMapper
        );
       verify(userRepository, never())
            .saveAndFlush(any(UserEntity.class));
    }

   @Test
    void shouldThrowServiceException_whenGroupNotFoundDuringCreate() {
        Long groupId = 1L;
        String login = "john.smith";
        when(userRepository.existsByLogin(login))
            .thenReturn(false);
        when(groupRepository.findById(groupId))
            .thenReturn(Optional.empty());

       ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.create(
                "John",
                "Smith",
                login,
                "password",
                groupId
            )
        );

       assertEquals("Group not found", exception.getMessage());
       verify(userRepository).existsByLogin(login);
        verify(groupRepository).findById(groupId);
        verify(userRepository, never())
            .saveAndFlush(any(UserEntity.class));
        verifyNoInteractions(studentRepository);
    }

   @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringCreate() {
        String login = "john.smith";
        Long groupId = 1L;
        FacultyEntity faculty =
            new FacultyEntity("Test faculty", "Test description");
        GroupEntity group =
            new GroupEntity(groupId, "Test group", faculty);
        when(userRepository.existsByLogin(login))
            .thenReturn(false);
        when(groupRepository.findById(groupId))
            .thenReturn(Optional.of(group));
        when(userRepository.saveAndFlush(any(UserEntity.class)))
            .thenThrow(new DataIntegrityViolationException("DB error"));

       ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.create(
                "John",
                "Smith",
                login,
                "password",
                groupId
            )
        );

       assertEquals(
            "database error due to a student creation",
            exception.getMessage()
        );
       verify(studentRepository, never())
            .saveAndFlush(any(StudentEntity.class));
    }

    void shouldReturnStudent_whenStudentExists() {
        Long studentId = 1L;
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        StudentEntity student =
            new StudentEntity(null, user);
        StudentDto expectedDto = mock(StudentDto.class);
        when(studentRepository.findByIdWithUser(studentId))
            .thenReturn(Optional.of(student));
        when(studentMapper.mapStudentWithUser(student))
            .thenReturn(expectedDto);

       StudentDto result = service.findById(studentId);

       assertSame(expectedDto, result);
       verify(studentRepository).findByIdWithUser(studentId);
        verify(studentMapper).mapStudentWithUser(student);
    }

   @Test
    void shouldThrowServiceException_whenStudentNotFound() {
        Long studentId = 1L;
        when(studentRepository.findByIdWithUser(studentId))
            .thenReturn(Optional.empty());

       ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.findById(studentId)
        );

       assertEquals("Student not found", exception.getMessage());
       verify(studentRepository).findByIdWithUser(studentId);
        verifyNoInteractions(studentMapper);
    }

    void shouldUpdateFirstName_whenStudentExists() {
        Long studentId = 1L;
        String newFirstName = "Michael";
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        StudentEntity student =
            new StudentEntity(null, user);
        StudentDto expectedDto = mock(StudentDto.class);
        when(studentRepository.findByIdWithUser(studentId))
            .thenReturn(Optional.of(student));
        when(studentMapper.mapStudentWithUser(student))
            .thenReturn(expectedDto);

       StudentDto result =
            service.updateFirstName(studentId, newFirstName);

       assertEquals(newFirstName, student.getUser().getFirstName());
        assertSame(expectedDto, result);
        verify(studentRepository).findByIdWithUser(studentId);
        verify(studentRepository).flush();
        verify(studentMapper).mapStudentWithUser(student);
    }

   @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringFirstNameUpdate() {
        Long studentId = 1L;
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        StudentEntity student =
            new StudentEntity(null, user);
        when(studentRepository.findByIdWithUser(studentId))
            .thenReturn(Optional.of(student));
        doThrow(new DataIntegrityViolationException("DB error"))
            .when(studentRepository)
            .flush();

       ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateFirstName(studentId, "Michael")
        );

       assertEquals(
            "Student name not updated due to a database exception",
            exception.getMessage()
        );
       verify(studentMapper, never())
            .mapStudentWithUser(any(StudentEntity.class));
    }

    void shouldUpdateLastName_whenStudentExists() {
        Long studentId = 1L;
        String newLastName = "Brown";
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        StudentEntity student =
            new StudentEntity(null, user);
        StudentDto expectedDto = mock(StudentDto.class);
        when(studentRepository.findByIdWithUser(studentId))
            .thenReturn(Optional.of(student));
        when(studentMapper.mapStudentWithUser(student))
            .thenReturn(expectedDto);

       StudentDto result =
            service.updateLastName(studentId, newLastName);

       assertEquals(newLastName, student.getUser().getLastName());
        assertSame(expectedDto, result);
        verify(studentRepository).findByIdWithUser(studentId);
        verify(studentRepository).flush();
        verify(studentMapper).mapStudentWithUser(student);
    }

   @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringLastNameUpdate() {
        Long studentId = 1L;
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        StudentEntity student =
            new StudentEntity(null, user);
        when(studentRepository.findByIdWithUser(studentId))
            .thenReturn(Optional.of(student));
        doThrow(new DataIntegrityViolationException("DB error"))
            .when(studentRepository)
            .flush();

       ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateLastName(studentId, "Brown")
        );

       assertEquals(
            "Database error due to updating student last name",
            exception.getMessage()
        );
       verify(studentMapper, never())
            .mapStudentWithUser(any(StudentEntity.class));
    }

    void shouldUpdateGroup_whenNewGroupProvided() {
        Long studentId = 1L;
        Long oldGroupId = 10L;
        Long newGroupId = 20L;
        FacultyEntity faculty =
            new FacultyEntity("Faculty", "Description");
        GroupEntity oldGroup =
            new GroupEntity(oldGroupId, "Old group", faculty);
        GroupEntity newGroup =
            new GroupEntity(newGroupId, "New group", faculty);
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        StudentEntity student =
            new StudentEntity(oldGroup, user);
        GroupDto groupDto = mock(GroupDto.class);
        StudentDto expectedDto = mock(StudentDto.class);
        when(studentRepository.findByIdWithGroupAndUser(studentId))
            .thenReturn(Optional.of(student));
        when(groupRepository.findById(newGroupId))
            .thenReturn(Optional.of(newGroup));
        when(groupMapper.map(newGroup))
            .thenReturn(groupDto);
        when(studentMapper.mapWithGroup(student, groupDto))
            .thenReturn(expectedDto);

       StudentDto result =
            service.updateGroup(studentId, newGroupId);

       assertSame(newGroup, student.getGroup());
        assertSame(expectedDto, result);
        verify(studentRepository)
            .findByIdWithGroupAndUser(studentId);
        verify(groupRepository).findById(newGroupId);
        verify(studentRepository).flush();
        verify(groupMapper).map(newGroup);
        verify(studentMapper).mapWithGroup(student, groupDto);
    }

   @Test
    void shouldThrowServiceException_whenStudentAlreadyBelongsToGroup() {
        Long studentId = 1L;
        Long groupId = 10L;
        FacultyEntity faculty =
            new FacultyEntity("Faculty", "Description");
        GroupEntity group =
            new GroupEntity(groupId, "Group", faculty);
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        StudentEntity student =
            new StudentEntity(group, user);
        GroupDto groupDto = mock(GroupDto.class);
        when(studentRepository.findByIdWithGroupAndUser(studentId))
            .thenReturn(Optional.of(student));
        when(groupRepository.findById(groupId))
            .thenReturn(Optional.of(group));
        when(groupMapper.map(group))
            .thenReturn(groupDto);

       ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateGroup(studentId, groupId)
        );

       assertEquals(
            "Student already belongs to group: " + groupId,
            exception.getMessage()
        );
       verify(studentRepository, never()).flush();
        verifyNoInteractions(studentMapper);
    }

   @Test
    void shouldThrowServiceException_whenNewGroupNotFound() {
        Long studentId = 1L;
        Long groupId = 20L;
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        StudentEntity student =
            new StudentEntity(null, user);
        when(studentRepository.findByIdWithGroupAndUser(studentId))
            .thenReturn(Optional.of(student));
        when(groupRepository.findById(groupId))
            .thenReturn(Optional.empty());

       ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateGroup(studentId, groupId)
        );

       assertEquals("Group not found", exception.getMessage());
       verify(studentRepository, never()).flush();
        verifyNoInteractions(groupMapper, studentMapper);
    }

   @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringGroupUpdate() {
        Long studentId = 1L;
        Long newGroupId = 20L;
        FacultyEntity faculty =
            new FacultyEntity("Faculty", "Description");
        GroupEntity oldGroup =
            new GroupEntity(10L, "Old group", faculty);
        GroupEntity newGroup =
            new GroupEntity(newGroupId, "New group", faculty);
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        StudentEntity student =
            new StudentEntity(oldGroup, user);
        GroupDto groupDto = mock(GroupDto.class);
        when(studentRepository.findByIdWithGroupAndUser(studentId))
            .thenReturn(Optional.of(student));
        when(groupRepository.findById(newGroupId))
            .thenReturn(Optional.of(newGroup));
        when(groupMapper.map(newGroup))
            .thenReturn(groupDto);
        doThrow(new DataIntegrityViolationException("DB error"))
            .when(studentRepository)
            .flush();

       ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateGroup(studentId, newGroupId)
        );

       assertEquals(
            "Database error due to updating group",
            exception.getMessage()
        );
       verify(studentMapper, never())
            .mapWithGroup(any(), any());
    }

    void shouldDeleteStudent_whenStudentExists() {
        Long studentId = 1L;
        StudentEntity student = mock(StudentEntity.class);
        when(studentRepository.findById(studentId))
            .thenReturn(Optional.of(student));

       service.delete(studentId);

       verify(studentRepository).findById(studentId);
        verify(studentRepository).delete(student);
        verify(studentRepository).flush();
    }

   @Test
    void shouldThrowServiceException_whenStudentNotFoundDuringDelete() {
        Long studentId = 1L;
        when(studentRepository.findById(studentId))
            .thenReturn(Optional.empty());

       ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.delete(studentId)
        );

       assertEquals("Student not found", exception.getMessage());
       verify(studentRepository, never())
            .delete(any(StudentEntity.class));
       verify(studentRepository, never()).flush();
    }

   @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringDelete() {
        Long studentId = 1L;
        StudentEntity student = mock(StudentEntity.class);
        when(studentRepository.findById(studentId))
            .thenReturn(Optional.of(student));
        doThrow(new DataIntegrityViolationException("DB error"))
            .when(studentRepository)
            .flush();

       ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.delete(studentId)
        );

       assertEquals(
            "Student not deleted due to a database exception",
            exception.getMessage()
        );
       verify(studentRepository).delete(student);
        verify(studentRepository).flush();
    }
}
