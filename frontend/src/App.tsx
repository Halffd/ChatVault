import React, { useState } from 'react';
import { ThemeProvider, createTheme, CssBaseline, Container, AppBar, Toolbar, Typography, Box, Tabs, Tab, Paper } from '@mui/material';
import FileUpload from './components/FileUpload';
import FileList from './components/FileList';
import LogViewer from './components/LogViewer';

const theme = createTheme({
  palette: {
    mode: 'light',
    primary: {
      main: '#1976d2',
    },
    secondary: {
      main: '#dc004e',
    },
  },
  components: {
    MuiCssBaseline: {
      styleOverrides: {
        body: {
          backgroundColor: '#f5f5f5',
        },
      },
    },
  },
});

const App: React.FC = () => {
  const [tabValue, setTabValue] = useState(0);
  const [refreshTrigger, setRefreshTrigger] = useState(0);
  const [username, setUsername] = useState('user1');

  const handleTabChange = (event: React.SyntheticEvent, newValue: number) => {
    setTabValue(newValue);
  };

  const handleUploadSuccess = () => {
    setRefreshTrigger(prev => prev + 1);
  };

  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <Box sx={{ flexGrow: 1 }}>
        <AppBar position="static">
          <Toolbar>
            <Typography variant="h6" component="div" sx={{ flexGrow: 1 }}>
              ChatVault
            </Typography>
          </Toolbar>
        </AppBar>
        
        <Container maxWidth="lg" sx={{ mt: 4, mb: 4 }}>
          <Paper sx={{ mb: 3, p: 2 }}>
            <Typography variant="h5" gutterBottom>
              Welcome to ChatVault
            </Typography>
            <Typography variant="body1" color="text.secondary">
              Upload and manage your files with real-time logging
            </Typography>
          </Paper>
          
          <Box sx={{ borderBottom: 1, borderColor: 'divider', mb: 3 }}>
            <Tabs value={tabValue} onChange={handleTabChange} aria-label="main tabs">
              <Tab label="File Manager" />
              <Tab label="Logs" />
            </Tabs>
          </Box>
          
          {tabValue === 0 && (
            <>
              <FileUpload 
                onUploadSuccess={handleUploadSuccess} 
                username={username} 
              />
              <FileList 
                username={username} 
                refreshTrigger={refreshTrigger} 
              />
            </>
          )}
          
          {tabValue === 1 && <LogViewer />}
        </Container>
      </Box>
    </ThemeProvider>
  );
};

export default App;
