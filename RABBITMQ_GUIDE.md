# RabbitMQ Implementation Guide

## Overview
This guide explains how RabbitMQ messaging works in the room-web-app, step by step.

---

## What is RabbitMQ?

RabbitMQ is a **message broker** - think of it as a post office:
- **Producer** = Person sending a letter
- **Exchange** = Post office sorting center
- **Queue** = Mailbox
- **Consumer** = Person receiving the letter
- **Message** = The letter itself

---

## Architecture Diagram

```
┌─────────────┐       ┌──────────────┐       ┌─────────────┐       ┌──────────────┐
│   Client    │──────▶│   Producer   │──────▶│  RabbitMQ   │──────▶│   Consumer   │
│             │       │ (AsyncService)│       │   Server    │       │  (Listener)  │
└─────────────┘       └──────────────┘       └─────────────┘       └──────────────┘
     POST                    │                      │                      │
  /rooms/{id}/clean          │                      │                      │
                             ▼                      ▼                      ▼
                      1. Create Message      2. Route Message      3. Process Message
                      {"id": "123",          via Exchange          - Get Room
                       "model": "ROOM"}      to Queue              - Clean Room
                                                                   - Log Result
```

---

## Step-by-Step Flow

### STEP 1: Configuration (AsyncConfig.java)

Before anything works, we need to set up RabbitMQ infrastructure:

```java
@Configuration
public class AsyncConfig {
    // Define names
    private static final String QUEUE_NAME = "room-cleaner";
    private static final String EXCHANGE_NAME = "operations";
```

#### 1.1 Create a Queue (Mailbox)
```java
@Bean
public Queue queue(){
    return new Queue(QUEUE_NAME, false);
}
```
- Creates a queue named **"room-cleaner"**
- This is where messages will wait to be processed
- `false` means the queue is not durable (won't survive server restart)

#### 1.2 Create an Exchange (Sorting Center)
```java
@Bean
public TopicExchange exchange(){
    return new TopicExchange(EXCHANGE_NAME);
}
```
- Creates an exchange named **"operations"**
- Exchange receives messages and decides which queue(s) to send them to
- **TopicExchange** allows routing based on patterns

#### 1.3 Create a Binding (Routing Rule)
```java
@Bean
public Binding binding(Queue queue, TopicExchange exchange){
    return BindingBuilder.bind(queue).to(exchange).with("landon.room.cleaner");
}
```
- Connects the exchange to the queue
- Says: "Any message sent to 'operations' exchange with routing key 'landon.room.cleaner' should go to 'room-cleaner' queue"

#### 1.4 Create a Consumer Container
```java
@Bean
public SimpleMessageListenerContainer container(ConnectionFactory connectionFactory,
                                                MessageListenerAdapter listenerAdapter){
    SimpleMessageListenerContainer container = new SimpleMessageListenerContainer();
    container.setConnectionFactory(connectionFactory);
    container.setQueueNames(QUEUE_NAME);
    container.setMessageListener(listenerAdapter);
    container.setAcknowledgeMode(AcknowledgeMode.AUTO);
    container.setDefaultRequeueRejected(false);
    container.setConcurrentConsumers(1);
    container.setMaxConcurrentConsumers(1);
    return container;
}
```
- Creates a listener that watches the "room-cleaner" queue
- When a message arrives, it calls the listener adapter
- **AcknowledgeMode.AUTO**: Automatically tells RabbitMQ "I received the message" after processing
- **setConcurrentConsumers(1)**: Only 1 consumer processes messages (no duplicates)

#### 1.5 Create Listener Adapter
```java
@Bean
public MessageListenerAdapter listenerAdapter(RoomCleanerListener listener){
    return new MessageListenerAdapter(listener, "receiveMessage");
}
```
- Wraps our RoomCleanerListener
- Tells Spring to call the `receiveMessage` method when a message arrives

---

### STEP 2: The Message (AsyncPayload.java)

```java
@Data
public class AsyncPayload {
    private UUID id;      // The room ID
    private String model; // Type of entity (e.g., "ROOM")
}
```

This is the structure of our message. When serialized to JSON, it looks like:
```json
{
  "id": "01b95b29-8155-4a80-b3c0-634adfb9af9d",
  "model": "ROOM"
}
```

---

### STEP 3: The Producer (AsyncService.java)

The producer **sends** messages to RabbitMQ.

```java
@Service
public class AsyncService {
    private static final String EXCHANGE_NAME = "operations";
    private static final String ROUTING_KEY = "landon.room.cleaner";

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public void publishRoomCleaningMessage(UUID roomId) {
        // 1. Create the payload
        AsyncPayload payload = new AsyncPayload();
        payload.setId(roomId);
        payload.setModel("ROOM");

        // 2. Convert to JSON string
        String message = objectMapper.writeValueAsString(payload);

        // 3. Send to RabbitMQ
        rabbitTemplate.convertAndSend(EXCHANGE_NAME, ROUTING_KEY, message);

        LOG.info("Published room cleaning message for room ID: {}", roomId);
    }
}
```

**What happens:**
1. Create a payload object with room ID and model type
2. Convert it to JSON string: `{"id":"123","model":"ROOM"}`
3. Send to the **"operations"** exchange with routing key **"landon.room.cleaner"**
4. RabbitMQ receives it and routes it to the **"room-cleaner"** queue (because of the binding)

---

### STEP 4: The Consumer (RoomCleanerListener.java)

The consumer **receives** and **processes** messages from RabbitMQ.

```java
@Component
public class RoomCleanerListener {
    private final ObjectMapper mapper;
    private final RoomService roomService;

    public void receiveMessage(String message){
        LOG.info("Received message: {}", message);

        // 1. Parse JSON string back to object
        AsyncPayload payload = mapper.readValue(message, AsyncPayload.class);

        // 2. Check if it's a ROOM message
        if("ROOM".equals(payload.getModel())){
            // 3. Get the room from database
            Room room = roomService.getRoomById(payload.getId());

            if(room != null){
                LOG.info("ROOM {}:{} needs to be cleaned up",
                         room.getNumber(), room.getId());

                // 4. Perform the cleaning
                roomService.cleanUpRoom(payload.getId());

                LOG.info("Room cleanup completed for room {}", room.getId());
            }
        }
    }
}
```

**What happens:**
1. Container detects a message in the queue
2. Calls `receiveMessage()` with the JSON string
3. Parses JSON back to AsyncPayload object
4. Validates it's a ROOM message
5. Fetches the room from the database
6. Calls the cleanup service
7. Logs completion
8. Spring automatically acknowledges the message (removes it from queue)

---

### STEP 5: The REST Endpoint (RoomApiController.java)

This is how a user triggers the whole process:

```java
@RestController
@RequestMapping("/api/rooms")
public class RoomApiController {
    private final AsyncService asyncService;

    @PostMapping("/{id}/clean")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void requestRoomCleaning(@PathVariable(name="id") UUID id){
        this.asyncService.publishRoomCleaningMessage(id);
    }
}
```

**What happens:**
1. User makes HTTP request: `POST /api/rooms/123/clean`
2. Controller receives the room ID
3. Calls AsyncService to publish a message
4. Immediately returns HTTP 202 (Accepted) to user
5. Message processing happens asynchronously in the background

---

## Complete Flow Example

Let's trace a complete request:

### Request:
```bash
curl -X POST http://localhost:8080/api/rooms/01b95b29-8155-4a80-b3c0-634adfb9af9d/clean
```

### What Happens:

1. **RoomApiController** receives POST request
   ```
   Request: POST /api/rooms/01b95b29-8155-4a80-b3c0-634adfb9af9d/clean
   ```

2. **AsyncService.publishRoomCleaningMessage()** is called
   ```java
   AsyncPayload payload = new AsyncPayload();
   payload.setId("01b95b29-8155-4a80-b3c0-634adfb9af9d");
   payload.setModel("ROOM");

   String json = {"id":"01b95b29-8155-4a80-b3c0-634adfb9af9d","model":"ROOM"}

   rabbitTemplate.convertAndSend("operations", "landon.room.cleaner", json);
   ```
   **Log:** `Published room cleaning message for room ID: 01b95b29-8155-4a80-b3c0-634adfb9af9d`

3. **RabbitMQ Exchange** receives the message
   - Exchange: "operations"
   - Routing Key: "landon.room.cleaner"
   - Checks bindings: "landon.room.cleaner" → "room-cleaner" queue
   - Routes message to queue

4. **Queue** stores the message
   - Queue: "room-cleaner"
   - Message waiting to be consumed

5. **SimpleMessageListenerContainer** detects new message
   - Pulls message from queue
   - Calls MessageListenerAdapter

6. **RoomCleanerListener.receiveMessage()** is called
   ```java
   // Receives: {"id":"01b95b29-8155-4a80-b3c0-634adfb9af9d","model":"ROOM"}
   ```
   **Log:** `Received message: {"id":"01b95b29-8155-4a80-b3c0-634adfb9af9d","model":"ROOM"}`

7. **Parse and process**
   ```java
   AsyncPayload payload = mapper.readValue(message, AsyncPayload.class);
   Room room = roomService.getRoomById(payload.getId());
   ```
   **Log:** `ROOM P2:01b95b29-8155-4a80-b3c0-634adfb9af9d needs to be cleaned up`

8. **Clean the room**
   ```java
   roomService.cleanUpRoom(payload.getId());
   ```
   **Log:** `Room cleanup completed for room 01b95b29-8155-4a80-b3c0-634adfb9af9d`

9. **Acknowledge message**
   - Spring automatically tells RabbitMQ: "Message processed successfully"
   - RabbitMQ removes message from queue

---

## Key Concepts

### 1. **Asynchronous Processing**
- When you call `/api/rooms/{id}/clean`, you get an immediate response
- The actual cleaning happens in the background
- User doesn't have to wait for cleaning to complete

### 2. **Decoupling**
- Producer (AsyncService) doesn't know about Consumer (RoomCleanerListener)
- They communicate only through RabbitMQ
- Can scale producers and consumers independently

### 3. **Message Acknowledgment**
- **AcknowledgeMode.AUTO**: Message is auto-acknowledged after successful processing
- If an exception occurs, message is rejected
- **setDefaultRequeueRejected(false)**: Failed messages are NOT re-queued (prevents infinite loops)

### 4. **Routing**
- Exchange receives ALL messages
- Routing key determines which queue(s) get the message
- Binding connects exchange → queue based on routing key pattern

---

## Testing

### 1. Start your application
```bash
mvn spring-boot:run
```

### 2. Check RabbitMQ is running
- Visit: http://localhost:15672 (default RabbitMQ management console)
- Login: guest/guest
- You should see:
  - Exchange: "operations"
  - Queue: "room-cleaner"
  - Binding: "landon.room.cleaner"

### 3. Get list of rooms
```bash
curl http://localhost:8080/api/rooms
```

### 4. Request room cleaning
```bash
curl -X POST http://localhost:8080/api/rooms/{room-id}/clean
```

### 5. Check logs
You should see:
```
INFO AsyncService : Published room cleaning message for room ID: {id}
INFO RoomCleanerListener : Received message: {"id":"{id}","model":"ROOM"}
INFO RoomCleanerListener : ROOM {number}:{id} needs to be cleaned up
INFO RoomCleanerListener : Room cleanup completed for room {id}
```

---

## Troubleshooting

### Message processed 3 times?
- **Problem**: Multiple concurrent consumers
- **Solution**: Already fixed with `setConcurrentConsumers(1)`

### Message keeps reprocessing forever?
- **Problem**: Exceptions not handled properly
- **Solution**: Already fixed with `setDefaultRequeueRejected(false)`

### Message not received by consumer?
- **Check**: RabbitMQ is running
- **Check**: Exchange exists
- **Check**: Queue exists
- **Check**: Binding exists with correct routing key
- **Check**: Application logs for connection errors

---

## Summary

**Producer Side:**
1. RoomApiController receives HTTP request
2. AsyncService creates AsyncPayload
3. AsyncService publishes to RabbitMQ exchange with routing key
4. Returns immediately to user

**RabbitMQ:**
1. Exchange receives message
2. Routes to queue based on binding
3. Queue stores message

**Consumer Side:**
1. SimpleMessageListenerContainer watches queue
2. Pulls message when available
3. Calls RoomCleanerListener.receiveMessage()
4. Processes the message
5. Acknowledges (removes from queue)

**The beauty:** Producer and Consumer are completely independent!
