package com.linkedin.roomwebapp.service;

import com.linkedin.roomwebapp.data.entity.RoomEntity;
import com.linkedin.roomwebapp.repository.RoomRepository;
import com.linkedin.roomwebapp.web.model.Room;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RoomService {
    private final RoomRepository roomRepository; //what this does is it declares a private final field named
    // roomRepository of type RoomRepository. This field will be used to interact with the data layer for Room entities.

    public RoomService(RoomRepository roomRepository){
        this.roomRepository= roomRepository; // This is the constructor for the RoomService class. It takes a RoomRepository object as a parameter
    }

    public List<Room> getAllRooms(){
        List<RoomEntity> entities = this.roomRepository.findAll(); //this will get all room entities from the database
        List<Room> rooms = new ArrayList<>(entities.size()); //preparing a list to hold the converted Room objects
        entities.forEach(e-> rooms.add(getRoomFromEntity(e)));// converting each RoomEntity to Room and adding to the list
        return rooms;// returning the list of Room objects
    } //this method retrieves all room entities from the database, converts them to Room objects, and returns them as a list.

    public Room getRoomById(UUID id){
        Optional<RoomEntity> entity = this.roomRepository.findById(id);
        if(entity.isEmpty()){
            return null; // or throw an exception based on your error handling strategy
        } else {
            return this.getRoomFromEntity(entity.get()); // converting the found entity to Room and returning it
        }
    }

    public Room addRoom(Room room){
        RoomEntity entity = this.getRoomEntityFromRoom(room); // converting Room to RoomEntity
        entity = this.roomRepository.save(entity); // saving the entity to the database
        return this.getRoomFromEntity(entity); // converting the saved entity back to Room and returning it
    }

    public Room updateRoom(Room room){
        RoomEntity entity = this.getRoomEntityFromRoom(room); // converting Room to RoomEntity
        entity = this.roomRepository.save(entity); // saving the updated entity to the database
        return this.getRoomFromEntity(entity); // converting the saved entity back to Room and returning it
    }

    public void deleteRoom(UUID id){
        this.roomRepository.deleteById(id); // deleting the room entity by its ID
    }

    public void cleanUpRoom(UUID id){
        // This method would contain the logic to mark a room as cleaned
        // For now, we'll just log that the room has been cleaned
        // You can add actual cleanup logic here as needed
    }

    private Room getRoomFromEntity(RoomEntity entity){
        return new Room(entity.getRoomId(), entity.getName(), entity.getNumber(), entity.getBedInfo());
    }

    private RoomEntity getRoomEntityFromRoom(Room room){
        return new RoomEntity(room.getId(), room.getName(), room.getNumber(), room.getInfo());

    }
}
