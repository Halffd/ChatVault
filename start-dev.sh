#!/bin/bash

# Start the backend in the background
echo "Starting Spring Boot backend..."
cd "$(dirname "$0")"
./gradlew bootRun > backend.log 2>&1 &
BACKEND_PID=$!
echo "Backend started with PID $BACKEND_PID"

# Start the frontend in the background
echo "Starting React frontend..."
cd frontend
npm start > ../frontend.log 2>&1 &
FRONTEND_PID=$!
echo "Frontend started with PID $FRONTEND_PID"

# Function to clean up processes
cleanup() {
    echo "Shutting down..."
    kill $BACKEND_PID $FRONTEND_PID 2>/dev/null
    exit 0
}

# Set up trap to catch interrupt signal (Ctrl+C)
trap cleanup INT

# Wait for processes to complete
wait $BACKEND_PID $FRONTEND_PID
