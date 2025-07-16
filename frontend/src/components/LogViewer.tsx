import React, { useEffect, useRef, useState } from 'react';
import { Paper, Typography, Box, TextField, Button, IconButton } from '@mui/material';
import { Client, IMessage } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import CloseIcon from '@mui/icons-material/Close';

const LogViewer: React.FC = () => {
  const [logs, setLogs] = useState<string[]>([]);
  const [connected, setConnected] = useState(false);
  const [message, setMessage] = useState('');
  const logsEndRef = useRef<HTMLDivElement>(null);
  const clientRef = useRef<Client | null>(null);

  useEffect(() => {
    // Initialize WebSocket connection
    const socket = new SockJS('http://localhost:8080/ws');
    const client = new Client({
      webSocketFactory: () => socket,
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
      onConnect: () => {
        console.log('Connected to WebSocket');
        setConnected(true);
        
        // Subscribe to the logs topic
        client.subscribe('/topic/logs', (message: IMessage) => {
          setLogs(prevLogs => [...prevLogs, message.body]);
        });
      },
      onDisconnect: () => {
        console.log('Disconnected from WebSocket');
        setConnected(false);
      },
      onStompError: (frame) => {
        console.error('Broker reported error: ' + frame.headers['message']);
        console.error('Additional details: ' + frame.body);
      },
    });

    client.activate();
    clientRef.current = client;

    // Clean up on unmount
    return () => {
      if (clientRef.current) {
        clientRef.current.deactivate();
      }
    };
  }, []);

  // Auto-scroll to bottom when new logs arrive
  useEffect(() => {
    if (logsEndRef.current) {
      logsEndRef.current.scrollIntoView({ behavior: 'smooth' });
    }
  }, [logs]);

  const handleSendMessage = () => {
    if (message.trim() && clientRef.current?.connected) {
      clientRef.current.publish({
        destination: '/app/log',
        body: message,
      });
      setMessage('');
    }
  };

  const clearLogs = () => {
    setLogs([]);
  };

  return (
    <Paper elevation={3} sx={{ p: 3, mt: 3 }}>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
        <Typography variant="h6">Real-time Logs</Typography>
        <Box>
          <IconButton onClick={clearLogs} size="small" title="Clear logs">
            <CloseIcon fontSize="small" />
          </IconButton>
        </Box>
      </Box>
      
      <Box 
        sx={{
          height: '300px',
          overflowY: 'auto',
          backgroundColor: '#1e1e1e',
          color: '#e0e0e0',
          p: 2,
          mb: 2,
          borderRadius: 1,
          fontFamily: 'monospace',
          whiteSpace: 'pre-wrap',
          fontSize: '0.875rem',
        }}
      >
        {connected ? (
          logs.length > 0 ? (
            <>
              {logs.map((log, index) => (
                <div key={index}>{log}</div>
              ))}
              <div ref={logsEndRef} />
            </>
          ) : (
            <div>No logs yet. Send a message to see it here.</div>
          )
        ) : (
          <div>Connecting to log server...</div>
        )}
      </Box>
      
      <Box display="flex" gap={1}>
        <TextField
          fullWidth
          variant="outlined"
          size="small"
          placeholder="Type a message to log..."
          value={message}
          onChange={(e) => setMessage(e.target.value)}
          onKeyPress={(e) => e.key === 'Enter' && handleSendMessage()}
          disabled={!connected}
        />
        <Button
          variant="contained"
          onClick={handleSendMessage}
          disabled={!connected || !message.trim()}
        >
          Send
        </Button>
      </Box>
      
      <Box mt={1}>
        <Typography variant="caption" color={connected ? 'success.main' : 'error'}>
          {connected ? 'Connected to log server' : 'Disconnected from log server'}
        </Typography>
      </Box>
    </Paper>
  );
};

export default LogViewer;
