package com.linkedin.roomwebapp.web.api;

import com.linkedin.roomwebapp.service.AsyncService;
import com.linkedin.roomwebapp.service.RoomService;
import com.linkedin.roomwebapp.web.model.Room;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rooms")
public class RoomApiController {

    private final RoomService roomService;
    private final AsyncService asyncService;

    public RoomApiController(RoomService roomService, AsyncService asyncService) {
        this.roomService = roomService;
        this.asyncService = asyncService;
    }

    @GetMapping
    public List<Room> getAll(){
        return this.roomService.getAllRooms();
    }

    @GetMapping("/{id}")
    public Room getRoom(@PathVariable(name="id") UUID id){
        return this.roomService.getRoomById(id);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Room addRoom(@RequestBody Room room){
        return this.roomService.addRoom(room);
    }
    @PutMapping("/{id}")
    public Room updateRoom(@PathVariable(name="id") UUID id, @RequestBody Room room){
        return this.roomService.updateRoom(room);
    }
    @DeleteMapping("/{id}")
    public void deleteRoom(@PathVariable(name="id") UUID id){
        this.roomService.deleteRoom(id);
    }

    @PostMapping("/{id}/clean")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void requestRoomCleaning(@PathVariable(name="id") UUID id){
        this.asyncService.publishRoomCleaningMessage(id);
    }
}
