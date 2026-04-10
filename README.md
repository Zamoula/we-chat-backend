# Modern Chat API (Spring Boot)

A robust, real-time Chat application backend built with Spring Boot. It features secure JWT-based authentication, multi-device session management, chat room capabilities (direct and group), and high-performance real-time messaging using WebSockets (STOMP/SockJS).

## 🚀 Features

- **Authentication & Security:** 
  - JWT-based authentication with `Bearer` tokens.
  - Granular session management: track connected devices, IP addresses, and user-agents.
  - Ability to forcefully logout specific devices or all devices remotely.
- **User Management:**
  - Standard user registration and profile management.
  - Online/Offline status tracking.
- **Chat Rooms:**
  - Create and manage `PRIVATE` or `GROUP` chat rooms.
  - Dynamic participant management.
- **Real-Time Messaging (WebSockets):**
  - STOMP over SockJS for robust, fallback-supported real-time communication.
  - Multi-media message type support (TEXT, IMAGE, FILE, SYSTEM).
  - Explicit message status tracking per user (`SENT`, `UNREAD`, `READ`, `DELETED`).

## 🛠️ Tech Stack

- **Java 17** 
- **Spring Boot 4.0.0**
  - Spring WebMVC (REST APIs)
  - Spring Security (JWT Authentication via `auth0/java-jwt`)
  - Spring Data JPA (Hibernate Object-Relational Mapping)
  - Spring WebSocket / STOMP
- **Database:** SQL Relational Database (via JPA/Hibernate)
- **Tooling:** Maven, Lombok

## 📐 Architecture & Domain Model

The domain architecture efficiently maps out complex real-time messaging constraints:
- `User` and `ChatRoom` map Many-to-Many.
- `Message` tracks the sender and the content.
- `MessageStatus` maps *each individual recipient* to a message to accurately display read receipts.
- `UserSession` logs JWT token usage (`jti`) alongside device fingerprints for secure session revocation.

### Class Diagram

```mermaid
classDiagram
    class UserStatus {
        <<enumeration>>
        ONLINE
        OFFLINE
    }
    class ChatRoomType {
        <<enumeration>>
        PRIVATE
        GROUP
    }
    class MessageType {
        <<enumeration>>
        TEXT
        IMAGE
        FILE
        SYSTEM
    }
    class Status {
        <<enumeration>>
        SENT
        READ
        UNREAD
        DELETED
    }

    class User {
        <<entity>>
        +UUID id
        +String username
        +String email
        -String password
        +UserStatus status
        +Set~ChatRoom~ chatRooms
    }
    class ChatRoom {
        <<entity>>
        +UUID id
        +String name
        +ChatRoomType type
        +List~Message~ messages
        +Set~User~ participants
    }
    class Message {
        <<entity>>
        +UUID id
        +String content
        +MessageType type
        +Set~MessageStatus~ statuses
        +User sender
        +ChatRoom chatRoom
    }
    class MessageStatus {
        <<entity>>
        +UUID id
        +Message message
        +User user
        +Status status
    }
    class UserSession {
        <<entity>>
        +UUID id
        +String jti
        +String deviceId
        +boolean revoked
    }

    User "*" <--> "*" ChatRoom : participants
    ChatRoom "1" --> "0..*" Message : contains
    Message "0..*" --> "1" User : sent by
    Message "1" --> "0..*" MessageStatus : has statuses
    MessageStatus "0..*" --> "1" User : read by
    User "1" -- "0..*" UserSession : identified by userId
```

**Class Diagram Details**

| Entity | Role in Architecture |
|--------|----------------------|
| **User** | The core participant. Attached to ChatRooms and has an individual status per Message. |
| **ChatRoom** | Acts as the channel container holding the message history and active participants. |
| **Message** | The underlying data payload (text, image) created by a User inside a ChatRoom. |
| **MessageStatus** | Tracks the `READ`/`UNREAD` receipt states granularly per recipient for every message. |
| **UserSession** | Handles multi-device security allowing the API to revoke specific tokens (`jti`). |

### WebSocket Sequence Diagram

```mermaid
sequenceDiagram
    autonumber
    
    actor Sender as Client A (Sender)
    participant Broker as STOMP Broker(/topic)
    participant Controller as ChatController
    participant Service as ChatService
    participant DB as Database
    actor Receiver as Client B (Receiver)

    rect rgb(240, 248, 255)
        note right of Sender: Flow 1: Connection & Subscription
        Sender->>Broker: CONNECT /ws-chat
        Broker-->>Sender: CONNECTED
        Sender->>Broker: SUBSCRIBE /topic/chatroom/{roomId}
        
        Receiver->>Broker: CONNECT /ws-chat
        Broker-->>Receiver: CONNECTED
        Receiver->>Broker: SUBSCRIBE /topic/chatroom/{roomId}
    end

    rect rgb(245, 255, 250)
        note right of Sender: Flow 2: Sending a New Message
        Sender->>Controller: SEND /app/chat/{roomId}/sendMessage<br/>(MessageRequest)
        
        activate Controller
        Controller->>Service: sendMessage(roomId, messageRequest)
        activate Service
        
        Service->>DB: Fetch ChatRoom & Sender User
        DB-->>Service: Valid Entities
        
        note over Service: Create Message Entity<br/>Create MessageStatuses for participants
        
        Service->>DB: Save Message & MessageStatuses
        DB-->>Service: Saved Message Entity
        
        Service-->>Controller: Saved Message Entity
        deactivate Service
        
        Controller->>Broker: convertAndSend("/topic/chatroom/{roomId}", savedMessage)
        deactivate Controller
        
        Broker-->>Sender: MESSAGE (savedMessage)
        Broker-->>Receiver: MESSAGE (savedMessage)
    end
    
    rect rgb(255, 250, 240)
        note right of Sender: Flow 3: Sending a Read Receipt
        Receiver->>Controller: SEND /app/chat/{roomId}/readMessage<br/>(ReadMessageDTO)
        
        activate Controller
        Controller->>Service: markMessageAsRead(roomId, readMessageDTO)
        activate Service
        
        Service->>DB: Fetch User & Target Message
        note over Service: Find MessageStatus matching user<br/>Update Status to READ
        Service->>DB: Save updated MessageStatus
        
        Service-->>Controller: (void)
        deactivate Service
        
        Controller->>Broker: convertAndSend("/topic/chatroom/{roomId}", readMessageDTO)
        deactivate Controller
        
        Broker-->>Receiver: MESSAGE (Read Receipt)
    end
```

**WebSocket Flow Details**

| Phase | STOMP Channel / Action | Description |
|-------|--------------------------|-------------|
| **1. Connect** | `CONNECT /ws-chat` | Establishes the real-time tunnel over SockJS. Clients immediately subscribe to room topics. |
| **2. Sending** | `SEND /app/chat/{id}/sendMessage` | Client triggers the payload. Service saves the `Message` and pre-populates `MessageStatus` as `UNREAD` for others. |
| **3. Reading** | `SEND /app/chat/{id}/readMessage` | Recipient views UI, triggering a receipt. Service flips targeted `MessageStatus` to `READ`. |
| **Broadcast** | `MESSAGE /topic/chatroom/...` | The Broker echoes changes (new message / read receipt) to all subscribed participants instantly. |

## 🔌 API Endpoints
All REST APIs are prefixed with `/api/v0`

### Authentication (`/authenticate`)
- `POST /register` - Register a new user
- `POST /login` - Login with credentials and device info
- `POST /logout` - Logout the current device token
- `POST /logout-all` - Revoke all active sessions
- `DELETE /me/devices/{sessionId}` - Revoke a specific device session
- `GET /sessions` - Get history of user sessions 

### Users (`/users`)
- `POST /` - Create a user
- `GET /{userId}` - Retrieve minimal user info
- `PUT /{userId}` - Update user profile
- `DELETE /{userId}` - Delete a user
- `GET /info` - Get details of currently authenticated user
- `GET /devices` - List currently active devices

### Chat Rooms (`/rooms`)
- `POST /` - Create a new chat room
- `GET /{userId}` - Get all rooms for a specific user
- `GET /{roomId}/messages` - Fetch message history for a room
- `GET /{roomId}/participants` - See who is in a room
- `POST /{roomId}/participate` - Add a user to a room
- `DELETE /{roomId}` - Delete a chat room

## 📡 WebSockets (STOMP) Details

1. **Connect Endpoint:** `/ws-chat`
2. **App Destination Prefix:** `/app`
3. **Broker Prefix:** `/topic`

### Messaging Flow:
- **Subscribe:** Clients subscribe to `/topic/chatroom/{roomId}`.
- **Send Message:** Dispatch payload to `/app/chat/{roomId}/sendMessage`.
- **Read Receipt:** Dispatch payload to `/app/chat/{roomId}/readMessage`.

## ⚙️ Running Locally

1. **Prerequisites:** Ensure Java 17 and your preferred SQL database are installed and running.
2. **Configuration:** 
   Update `src/main/resources/application.properties` or `application.yml` with your database credentials and `jwt_secret`.
3. **Run Application:**
   ```bash
   # Using Maven
   ./mvnw spring-boot:run
   ```
4. The server will start on default port `8080` (or as configured).
