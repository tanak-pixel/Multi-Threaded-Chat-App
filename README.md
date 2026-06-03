# 🔗 Multi-Threaded Real-Time Chat Server

A professional-grade Java chat application featuring real-time messaging, private messaging system, and SQLite database persistence.

## 📋 Project Architecture

```
Chat Server/
├── src/                          # Source files
│   ├── ChatServer.java           # Main server (port 5000)
│   ├── ChatClient.java           # Client UI
│   ├── ClientHandler.java        # Per-client thread handler
│   └── DatabaseManager.java      # SQLite persistence layer
├── bin/                          # Compiled .class files
├── lib/                          # External dependencies
│   └── sqlite-jdbc-3.45.0.0.jar  # SQLite JDBC driver
└── chat_history.db               # SQLite database (auto-created)
```

## 🚀 Quick Start

### 1. **Compile** (from Chat Server directory)
```bash
javac -cp "lib/sqlite-jdbc-3.45.0.0.jar" -d bin src/*.java
```

### 2. **Start Server**
```bash
java -cp "bin;lib/sqlite-jdbc-3.45.0.0.jar" ChatServer
```
✓ Output: `SFA Lumberjack Chat Server starting on port 5000...`

### 3. **Start Client(s)** (open multiple terminals)
```bash
java -cp "bin" ChatClient
```
- Enter a username when prompted
- Type messages and press Enter

## 💬 Features

### Public Messaging
Type a regular message to broadcast to all connected users:
```
> Hello everyone!
```

### 🔒 Private Messaging
Send a message visible only to a specific user:
```
> /msg Alice This is secret!
```
**Output:** `[PM to Alice]: This is secret!`  
Alice receives: `[PM from You]: This is secret!`

### 📜 Chat History
Retrieve the last 10 messages from the database:
```
> /history
```
**Output:** List of messages with timestamps from chat_history.db

### ❌ Disconnect
```
> /quit
```

## 🏗️ Technical Deep-Dive

### Multi-Threading Architecture
- **Main Thread**: Accepts incoming client socket connections
- **ClientHandler Threads**: Dedicated thread per connected client handles I/O operations
- **Thread-Safe Collections**: `ConcurrentHashSet` for active clients synchronization

### Private Messaging System
```
Message Format: /msg <username> <message>
Parsing: Split input into 3 parts (command, target, content)
Routing: Searches activeClients set for matching username
Delivery: Sends only to sender and recipient
```

### Database Layer
- **Driver**: org.sqlite.JDBC (SQLite3)
- **Table**: `ChatLogs(Id, Sender, Message, Timestamp)`
- **Persistence**: Public messages auto-saved on send
- **Query**: `/history` pulls 10 most recent messages in chronological order

## 📊 Code Overview

### ChatServer.java (Main)
- Initializes SQLite database
- Creates ServerSocket on port 5000
- Spawns ClientHandler thread for each connection
- Provides broadcastMessage() static method

### ClientHandler.java (Per-Client Logic)
- Receives username on connection
- Parses commands: `/msg`, `/history`, `/quit`
- Routes messages to appropriate recipients
- Logs public messages to database
- Thread-safe operations with synchronized blocks

### DatabaseManager.java (Persistence)
- Gracefully handles missing JDBC dependencies
- Creates ChatLogs table if not exists
- `logMessage(sender, message)` - inserts into DB
- `getChatHistory(limit)` - retrieves past messages

### ChatClient.java (User Interface)
- Connects to server on localhost:5000
- Background thread listens for incoming messages
- Main thread handles user input
- No modifications needed for server features

## 📈 Resume Summary

**Multi-Threaded Real-Time Chat Server** | *Java, Socket Networking, SQLite, Concurrency*

- Engineered a low-level network server using Java TCP Sockets (`java.net`), supporting asynchronous real-time message routing for concurrent client instances.
- Implemented multi-threaded connection handling by scaling dedicated execution threads per user, eliminating network bottlenecking and thread-blocking UI lag.
- Structured a local database persistence tier using SQLite to log public interactions securely, allowing users to query archived message histories using dynamic SQL commands.
- Developed a command-driven private messaging system supporting targeted inter-client communication without broadcasting to entire chat room.

## 🔧 Troubleshooting

**"Address already in use: bind"**
- Port 5000 is taken. Kill existing Java processes: `taskkill /IM java.exe /F`

**"No suitable driver found"**
- Database will be unavailable, but chat still works. Use jar files from lib/

**Client won't connect**
- Ensure server started first
- Check firewall allows port 5000
- Verify correct IP (localhost or 127.0.0.1)

## 🎓 Learning Outcomes

- ✓ Java Socket Programming (TCP/IP)
- ✓ Multi-threading & Thread Synchronization
- ✓ Concurrent Collections (ConcurrentHashSet)
- ✓ Database Integration (JDBC, SQL)
- ✓ Command Parsing & Routing
- ✓ Graceful Error Handling
- ✓ Professional Project Structure
