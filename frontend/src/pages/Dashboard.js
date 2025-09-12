import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const Dashboard = () => {
  const [quizzes, setQuizzes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  
  const { user } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    if (!user) {
      navigate('/login');
      return;
    }
    
    // Add a small delay to ensure user data is fully loaded
    const timer = setTimeout(() => {
      fetchQuizzes();
    }, 100);
    
    return () => clearTimeout(timer);
  }, [user, navigate]);

  const fetchQuizzes = async () => {
    try {
      let response;
      
      if (user.role === 'ADMIN') {
        // Admins can see all tournaments
        response = await api.get('/api/tournaments');
        setQuizzes(response.data.tournaments || []);
      } else if (user.role === 'PLAYER') {
        // Players see available tournaments
        response = await api.get('/api/participation/available-tournaments');
        setQuizzes(response.data.tournaments || []);
      } else {
        // Fallback: try to get tournaments by status
        response = await api.get('/api/tournaments/status/ongoing');
        setQuizzes(response.data.tournaments || []);
      }
    } catch (error) {
      console.error('Error fetching tournaments:', error);
      
      // If the specific endpoint fails, try a fallback
      try {
        const fallbackResponse = await api.get('/api/tournaments/status/ongoing');
        setQuizzes(fallbackResponse.data.tournaments || []);
        setError(''); // Clear error if fallback works
      } catch (fallbackError) {
        setError('Failed to load tournaments. Please try again later.');
        console.error('Fallback also failed:', fallbackError);
      }
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="container">
        <div style={{ textAlign: 'center', padding: '50px' }}>
          Loading...
        </div>
      </div>
    );
  }

  return (
    <div className="container">
      <div style={{ marginBottom: '30px' }}>
