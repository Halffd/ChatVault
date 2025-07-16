# ChatVault

A full-stack application for file management with real-time logging built with Spring Boot and React.

## Features

- File upload and download
- Real-time log viewing
- User-based file management
- Responsive web interface
- WebSocket-based real-time updates

## Prerequisites

- Java 17 or higher
- Node.js 16+ and npm
- PostgreSQL 13+

## Setup

### Database Setup

1. Create a PostgreSQL database named `vault`
2. Create a user with the following SQL commands:
   ```sql
   CREATE USER root WITH PASSWORD '123';
   GRANT ALL PRIVILEGES ON DATABASE vault TO root;
   ```

### Backend Setup

1. Navigate to the project root directory
2. Build the project:
   ```bash
   ./gradlew build
   ```

### Frontend Setup

1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```
2. Install dependencies:
   ```bash
   npm install
   ```

## Running the Application

### Development Mode

Run the following command from the project root to start both frontend and backend:

```bash
./start-dev.sh
```

This will start:
- Backend server at http://localhost:8080
- Frontend development server at http://localhost:3000

### Production Build

1. Build the frontend for production:
   ```bash
   cd frontend
   npm run build
   ```
2. The built files will be in the `frontend/build` directory
3. Run the Spring Boot application:
   ```bash
   ./gradlew bootRun
   ```

## API Endpoints

- `POST /api/files/upload` - Upload a file
- `GET /api/files` - List all files
- `GET /api/files/{id}` - Download a file
- `DELETE /api/files/{id}` - Delete a file
- `GET /api/messages` - Get all chat messages
- `POST /api/messages` - Send a chat message

## WebSocket Endpoints

- `/ws` - WebSocket endpoint
- `/topic/logs` - Subscribe to log messages
- `/app/log` - Send log messages

## Configuration

Edit `src/main/resources/application.properties` to configure:
- Database connection
- File upload directory
- Server port
- Logging settings

## License

MIT
