package com.ua.foxminded.universityscheduleproject.mapper;

import com.ua.foxminded.universityscheduleproject.model.dto.BuildingDto;
import com.ua.foxminded.universityscheduleproject.model.dto.RoomDto;
import com.ua.foxminded.universityscheduleproject.model.entity.RoomEntity;
import org.springframework.stereotype.Component;

@Component
public class RoomMapper {

    public RoomDto map(RoomEntity room) {
        return RoomDto.builder().id(room.getId()).number(room.getNumber()).capacity(room.getCapacity()).build();
    }

    public RoomDto mapWithBuilding(RoomEntity room, BuildingDto building) {
        return RoomDto.builder().id(room.getId()).number(room.getNumber()).capacity(room.getCapacity())
            .building(building).build();
    }
}
