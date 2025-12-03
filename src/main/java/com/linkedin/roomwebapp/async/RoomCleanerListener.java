package com.linkedin.roomwebapp.async;

import tools.jackson.databind.ObjectMapper;
import com.linkedin.roomwebapp.service.RoomService;
import com.linkedin.roomwebapp.web.model.Room;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class RoomCleanerListener {
    private static final Logger LOG = LoggerFactory.getLogger(RoomCleanerListener.class);

    private final ObjectMapper mapper;

    private final RoomService roomService;

    public RoomCleanerListener(ObjectMapper mapper, RoomService roomService) {
        this.mapper = mapper;
        this.roomService = roomService;
    }//constructor injection of ObjectMapper and RoomService

    public void receiveMessage(String message){
        try {
            LOG.info("Received message: {}", message);
            AsyncPayload payload = mapper.readValue(message, AsyncPayload.class);
            if("ROOM".equals(payload.getModel())){
                Room room = roomService.getRoomById(payload.getId());
                if(room != null){
                    LOG.info("ROOM {}:{} needs to be cleaned up", room.getNumber(), room.getId());
                    roomService.cleanUpRoom(payload.getId());
                    LOG.info("Room cleanup completed for room {}", room.getId());
                } else {
                    LOG.error("Room not found with ID: {}", payload.getId());
                }
            }else{
                LOG.warn("Unknown model type: {}", payload.getModel());
            }
        } catch (Exception e) {
            LOG.error("Error processing message: {}", message, e);
            // Re-throw the exception to let Spring AMQP handle the message rejection
            throw new RuntimeException("Failed to process message", e);
        }
    }//this method processes incoming messages, deserializes them into AsyncPayload objects, and invokes the room cleanup logic



}
