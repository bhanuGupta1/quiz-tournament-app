import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const Profile = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  
  const [quizHistory, setQuizHistory] = useState([]);
  const [participatedTournaments, setParticipatedTournaments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!user) {
      navigate('/login');
      return;
    }
    fetchProfileData();
  }, [user, navigate]);

  const fetchProfileData = async () => {
    try {
      if (user.role === 'PLAYER') {
        const [historyResponse, tournamentsResponse] = await Promise.all([
          api.get('/api/participation/my-quiz-history'),
          api.get('/api/participation/my-tournaments')
        ]);
        
        setQuizHistory(historyResponse.data.quizHistory || []);
        setParticipatedTournaments(tournamentsResponse.data.tournaments || []);
      }
    } catch (error) {
      setError('Failed to load profile data');
      console.error('Error fetching profile data:', error);
    } finally {
      setLoading(false);
    }
  };

  const getGradeColor = (grade) => {
    switch (grade) {
      case 'A': return '#28a745';
      case 'B': return '#17a2b8';
      case 'C': return '#ffc107';
      case 'D': return '#fd7e14';
      case 'F': return '#dc3545';
      default: return '#6c757d';
    }
  };

  if (loading) {
    return (
      <div className="container">
        <div style={{ textAlign: 'center', padding: '50px' }}>
          Loading profile...
        </div>
      </div>
    );
  }

  return (
    <div className="container">
      {/* Profile Header */}
      <div className="card" style={{ marginBottom: '30px' }}>
        <h1>👤 My Profile</h1>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '20px', marginTop: '20px' }}>
          <div>
            <strong>Username:</strong>
            <div>{user.username}</div>
          </div>
          <div>
            <strong>Name:</strong>
            <div>{user.firstName} {user.lastName}</div>
          </div>
          <div>
            <strong>Email:</strong>
            <div>{user.email}</div>
          </div>
          <div>
            <strong>Role:</strong>
            <div style={{ 
              padding: '4px 8px', 
              borderRadius: '4px', 
              backgroundColor: user.role === 'ADMIN' ? '#dc3545' : '#007bff',
              color: 'white',
              display: 'inline-block',
              fontSize: '14px',
              fontWeight: 'bold'
            }}>
              {user.role}
            </div>
          </div>
          {user.city && (
            <div>
              <strong>City:</strong>
              <div>{user.city}</div>
            </div>
          )}
          {user.phoneNumber && (
            <div>
              <strong>Phone:</strong>
              <div>{user.phoneNumber}</div>
            </div>
          )}
          {user.preferredCategory && (
            <div>
              <strong>Preferred Category:</strong>
              <div>{user.preferredCategory}</div>
            </div>
          )}
        </div>
      </div>

      {error && (
        <div style={{ 
          background: '#f8d7da', 
          color: '#721c24', 
          padding: '12px', 
          borderRadius: '4px', 
          marginBottom: '20px' 
        }}>
          {error}
        </div>
      )}

      {/* Player Statistics */}
      {user.role === 'PLAYER' && quizHistory.length > 0 && (
        <div className="card" style={{ marginBottom: '30px' }}>
          <h3>📊 My Statistics</h3>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(150px, 1fr))', gap: '20px', marginTop: '20px' }}>
            <div style={{ textAlign: 'center', padding: '15px', background: '#f8f9fa', borderRadius: '6px' }}>
              <strong>Tournaments Completed</strong>
              <div style={{ fontSize: '2rem', fontWeight: 'bold', color: '#007bff' }}>
                {quizHistory.length}
              </div>
            </div>
