package com.linkedin.roomwebapp.service;

import com.linkedin.roomwebapp.async.AsyncPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Service
public class AsyncService {
    private static final Logger LOG = LoggerFactory.getLogger(AsyncService.class);
    private static final String EXCHANGE_NAME = "operations";
    private static final String ROUTING_KEY = "landon.room.cleaner";

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public AsyncService(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishRoomCleaningMessage(UUID roomId) {
        try {
            AsyncPayload payload = new AsyncPayload();
            payload.setId(roomId);
            payload.setModel("ROOM");

            String message = objectMapper.writeValueAsString(payload);

            rabbitTemplate.convertAndSend(EXCHANGE_NAME, ROUTING_KEY, message);

            LOG.info("Published room cleaning message for room ID: {}", roomId);
        } catch (Exception e) {
            LOG.error("Failed to serialize message for room ID: {}", roomId, e);
            throw new RuntimeException("Failed to publish room cleaning message", e);
        }
    }
}
