package com.ua.foxminded.universityscheduleproject.model.dto;

import java.util.List;

public class BuildingDto {

    private final Long id;
    private final String name;
    private final String address;
    private final List<RoomDto> rooms;

    private BuildingDto(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.address = builder.address;
        this.rooms = builder.rooms;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public List<RoomDto> getRooms() {
        return rooms;
    }

    public static class Builder {

        private Long id;
        private String name;
        private String address;
        private List<RoomDto> rooms;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder rooms(List<RoomDto> rooms) {
            this.rooms = rooms;
            return this;
        }

        public BuildingDto build() {
            return new BuildingDto(this);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
