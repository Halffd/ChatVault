import React, { useState } from 'react';
import { Button, Paper, Typography, Box, LinearProgress } from '@mui/material';
import CloudUploadIcon from '@mui/icons-material/CloudUpload';
import axios from 'axios';

interface FileUploadProps {
  onUploadSuccess: () => void;
  username: string;
}

const FileUpload: React.FC<FileUploadProps> = ({ onUploadSuccess, username }) => {
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [uploading, setUploading] = useState(false);
  const [progress, setProgress] = useState(0);

  const handleFileChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    if (event.target.files && event.target.files.length > 0) {
      setSelectedFile(event.target.files[0]);
    }
  };

  const handleUpload = async () => {
    if (!selectedFile) return;

    const formData = new FormData();
    formData.append('file', selectedFile);
    formData.append('username', username);

    try {
      setUploading(true);
      setProgress(0);
      
      await axios.post('http://localhost:8080/api/files/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
        onUploadProgress: (progressEvent) => {
          const percentCompleted = Math.round(
            (progressEvent.loaded * 100) / (progressEvent.total || 1)
          );
          setProgress(percentCompleted);
        },
      });

      setSelectedFile(null);
      onUploadSuccess();
    } catch (error) {
      console.error('Error uploading file:', error);
    } finally {
      setUploading(false);
    }
  };

  return (
    <Paper elevation={3} sx={{ p: 3, mb: 3 }}>
      <Typography variant="h6" gutterBottom>
        Upload File
      </Typography>
      <Box display="flex" alignItems="center" gap={2} mb={2}>
        <Button
          variant="contained"
          component="label"
          startIcon={<CloudUploadIcon />}
          disabled={uploading}
        >
          Choose File
          <input
            type="file"
            hidden
            onChange={handleFileChange}
            disabled={uploading}
          />
        </Button>
        <Typography>
          {selectedFile ? selectedFile.name : 'No file selected'}
        </Typography>
      </Box>
      {selectedFile && (
        <Button
          variant="contained"
          color="primary"
          onClick={handleUpload}
          disabled={uploading}
          fullWidth
        >
          {uploading ? 'Uploading...' : 'Upload'}
        </Button>
      )}
      {uploading && (
        <Box sx={{ width: '100%', mt: 2 }}>
          <LinearProgress variant="determinate" value={progress} />
          <Typography variant="body2" color="text.secondary" align="center" mt={1}>
            {`${progress}%`}
          </Typography>
        </Box>
      )}
    </Paper>
  );
};

export default FileUpload;
