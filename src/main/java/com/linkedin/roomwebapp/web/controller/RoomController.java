package com.linkedin.roomwebapp.web.controller;


import com.linkedin.roomwebapp.data.entity.RoomEntity;
import com.linkedin.roomwebapp.repository.RoomRepository;
import com.linkedin.roomwebapp.service.RoomService;
import com.linkedin.roomwebapp.web.model.Room;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }


    @GetMapping
    public String getRoomsPage(Model model) {
        model.addAttribute("rooms", this.roomService.getAllRooms());
        return "rooms";
    } //this method handles GET requests to "/rooms" and returns
    // the "rooms" view with a list of all rooms added to the model

}
