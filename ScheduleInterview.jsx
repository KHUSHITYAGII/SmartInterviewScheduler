import React, { useState, useEffect } from 'react';
import {
  Container, Paper, Typography, TextField, Button, 
  FormControl, InputLabel, Select, MenuItem, Chip,
  Grid, Alert, CircularProgress, Box
} from '@mui/material';
import { DateTimePicker } from '@mui/x-date-pickers/DateTimePicker';
import axios from 'axios';

const ScheduleInterview = () => {
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    candidateId: '',
    interviewerIds: [],
    preferredStartTime: new Date(),
    preferredEndTime: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000), // 1 week from now
    duration: 60,
    candidateTimezone: 'Asia/Kolkata'
  });
  
  const [availableSlots, setAvailableSlots] = useState([]);
  const [selectedSlot, setSelectedSlot] = useState(null);
  const [candidates, setCandidates] = useState([]);
  const [interviewers, setInterviewers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    fetchCandidates();
    fetchInterviewers();
  }, []);

  const fetchCandidates = async () => {
    try {
      const response = await axios.get('/api/users/candidates');
      setCandidates(response.data);
    } catch (error) {
      setError('Failed to fetch candidates');
    }
  };

  const fetchInterviewers = async () => {
    try {
      const response = await axios.get('/api/users/interviewers');
      setInterviewers(response.data);
    } catch (error) {
      setError('Failed to fetch interviewers');
    }
  };

  const findAvailableSlots = async () => {
    if (!formData.candidateId || formData.interviewerIds.length === 0) {
      setError('Please select candidate and interviewers');
      return;
    }

    setLoading(true);
    setError('');
    
    try {
      const params = {
        candidateId: formData.candidateId,
        interviewerIds: formData.interviewerIds,
        startTime: formData.preferredStartTime.toISOString(),
        endTime: formData.preferredEndTime.toISOString(),
        duration: formData.duration
      };
      
      const response = await axios.get('/api/interviews/available-slots', { params });
      setAvailableSlots(response.data);
      
      if (response.data.length === 0) {
        setError('No available slots found for the selected time range');
      }
    } catch (error) {
      setError('Failed to find available slots');
    } finally {
      setLoading(false);
    }
  };

  const scheduleInterview = async () => {
    if (!selectedSlot) {
      setError('Please select a time slot');
      return;
    }

    setLoading(true);
    setError('');
    
    try {
      const requestData = {
        ...formData,
        preferredStartTime: selectedSlot.startTime,
        preferredEndTime: selectedSlot.endTime
      };
      
      const response = await axios.post('/api/interviews/schedule', requestData);
      setSuccess('Interview scheduled successfully!');
      setFormData({
        title: '',
        description: '',
        candidateId: '',
        interviewerIds: [],
        preferredStartTime: new Date(),
        preferredEndTime: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000),
        duration: 60,
        candidateTimezone: 'Asia/Kolkata'
      });
      setAvailableSlots([]);
      setSelectedSlot(null);
    } catch (error) {
      setError('Failed to schedule interview');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Container maxWidth="md" sx={{ mt: 4 }}>
      <Paper elevation={3} sx={{ p: 4 }}>
        <Typography variant="h4" gutterBottom align="center">
          Schedule Interview
        </Typography>
        
        {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
        {success && <Alert severity="success" sx={{ mb: 2 }}>{success}</Alert>}
        
        <Grid container spacing={3}>
          <Grid item xs={12}>
            <TextField
              fullWidth
              label="Interview Title"
              value={formData.title}
              onChange={(e) => setFormData({...formData, title: e.target.value})}
              required
            />
          </Grid>
          
          <Grid item xs={12}>
            <TextField
              fullWidth
              label="Description"
              multiline
              rows={3}
              value={formData.description}
              onChange={(e) => setFormData({...formData, description: e.target.value})}
            />
          </Grid>
          
          <Grid item xs={12} md={6}>
            <FormControl fullWidth required>
              <InputLabel>Candidate</InputLabel>
              <Select
                value={formData.candidateId}
                onChange={(e) => setFormData({...formData, candidateId: e.target.value})}
              >
                {candidates.map(candidate => (
                  <MenuItem key={candidate.id} value={candidate.id}>
                    {candidate.name} ({candidate.email})
                  </MenuItem>
                ))}
              </Select>
            </FormControl>
          </Grid>
          
          <Grid item xs={12} md={6}>
            <FormControl fullWidth required>
              <InputLabel>Interviewers</InputLabel>
              <Select
                multiple
                value={formData.interviewerIds}
                onChange={(e) => setFormData({...formData, interviewerIds: e.target.value})}
                renderValue={(selected) => (
                  <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 0.5 }}>
                    {selected.map((value) => {
                      const interviewer = interviewers.find(i => i.id === value);
                      return <Chip key={value} label={interviewer?.name} size="small" />;
                    })}
                  </Box>
                )}
              >
                {interviewers.map(interviewer => (
                  <MenuItem key={interviewer.id} value={interviewer.id}>
                    {interviewer.name}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>
          </Grid>
          
          <Grid item xs={12} md={4}>
            <TextField
              fullWidth
              label="Duration (minutes)"
              type="number"
              value={formData.duration}
              onChange={(e) => setFormData({...formData, duration: parseInt(e.target.value)})}
              inputProps={{ min: 15, max: 480 }}
            />
          </Grid>
          
          <Grid item xs={12} md={4}>
            <DateTimePicker
              label="Preferred Start Time"
              value={formData.preferredStartTime}
              onChange={(newValue) => setFormData({...formData, preferredStartTime: newValue})}
              renderInput={(params) => <TextField {...params} fullWidth />}
            />
          </Grid>
          
          <Grid item xs={12} md={4}>
            <DateTimePicker
              label="Preferred End Time"
              value={formData.preferredEndTime}
              onChange={(newValue) => setFormData({...formData, preferredEndTime: newValue})}
              renderInput={(params) => <TextField {...params} fullWidth />}
            />
          </Grid>
          
          <Grid item xs={12} sx={{ textAlign: 'center' }}>
            <Button
              variant="contained"
              onClick={findAvailableSlots}
              disabled={loading}
              size="large"
            >
              {loading ? <CircularProgress size={24} /> : 'Find Available Slots'}
            </Button>
          </Grid>
        </Grid>
        
        {availableSlots.length > 0 && (
          <Box sx={{ mt: 4 }}>
            <Typography variant="h6" gutterBottom>
              Available Time Slots
            </Typography>
            <Grid container spacing={2}>
              {availableSlots.map((slot, index) => (
                <Grid item xs={12} md={6} key={index}>
                  <Paper
                    elevation={selectedSlot === slot ? 3 : 1}
                    sx={{
                      p: 2,
                      cursor: 'pointer',
                      border: selectedSlot === slot ? '2px solid #1976d2' : 'none',
                      '&:hover': { elevation: 2 }
                    }}
                    onClick={() => setSelectedSlot(slot)}
                  >
                    <Typography variant="body1">
                      {new Date(slot.startTime).toLocaleString()}
                    </Typography>
                    <Typography variant="body2" color="text.secondary">
                      Duration: {formData.duration} minutes
                    </Typography>
                    <Typography variant="body2" color="text.secondary">
                      Room: {slot.availableRoom?.name || 'Virtual Meeting'}
                    </Typography>
                  </Paper>
                </Grid>
              ))}
            </Grid>
            
            {selectedSlot && (
              <Box sx={{ mt: 3, textAlign: 'center' }}>
                <Button
                  variant="contained"
                  color="success"
                  onClick={scheduleInterview}
                  disabled={loading}
                  size="large"
                >
                  {loading ? <CircularProgress size={24} /> : 'Schedule Interview'}
                </Button>
              </Box>
            )}
          </Box>
        )}
      </Paper>
    </Container>
  );
};

export default ScheduleInterview;