package com.ua.foxminded.universityscheduleproject.model.entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "rooms")
public class RoomEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "room_id_seq")
    @SequenceGenerator(name = "room_id_seq", sequenceName = "room_id_seq",
            allocationSize = 1)
    private Long id;

    @Column(name = "number")
    private Long number;

    @Column(name = "capacity")
    private Long capacity;

    @ManyToOne
    @JoinColumn(name = "building_id")
    private BuildingEntity building;

    @OneToMany(mappedBy = "room")
    private List<LessonEntity> lessons;

    protected RoomEntity() {
    }

    public RoomEntity(Long number, Long capacity, BuildingEntity building) {
        this.number = number;
        this.capacity = capacity;
        this.building = building;
    }

    public RoomEntity(Long id, Long number, Long capacity, BuildingEntity building) {
        this.id = id;
        this.number = number;
        this.capacity = capacity;
        this.building = building;
    }

    public RoomEntity(Long number, Long capacity) {
        this.number = number;
        this.capacity = capacity;
    }

    public Long getId() {
        return id;
    }

    public Long getNumber() {
        return number;
    }

    public Long getCapacity() {
        return capacity;
    }

    public BuildingEntity getBuilding() {
        return building;
    }

    public List<LessonEntity> getLessons() {
        return lessons;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNumber(Long number) {
        this.number = number;
    }

    public void setCapacity(Long capacity) {
        this.capacity = capacity;
    }

    public void setBuilding(BuildingEntity building) {
        this.building = building;
    }
}
