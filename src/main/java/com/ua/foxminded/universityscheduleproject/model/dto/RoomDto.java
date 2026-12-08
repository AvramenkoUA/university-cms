package com.ua.foxminded.universityscheduleproject.model.dto;


public class RoomDto {

    private final Long id;
    private final Long number;
    private final Long capacity;
    private final BuildingDto building;


    private RoomDto(Builder builder) {
        this.id = builder.id;
        this.number = builder.number;
        this.capacity = builder.capacity;
        this.building = builder.building;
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

    public BuildingDto getBuilding() {
        return building;
    }

    public static class Builder {
        private Long id;
        private Long number;
        private Long capacity;
        private BuildingDto building;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder number(Long number) {
            this.number = number;
            return this;
        }

        public Builder capacity(Long capacity) {
            this.capacity = capacity;
            return this;
        }

        public Builder building(BuildingDto building) {
            this.building = building;
            return this;
        }

        public RoomDto build() {
            return new RoomDto(this);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
