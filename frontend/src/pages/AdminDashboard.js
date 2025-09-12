import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const AdminDashboard = () => {
  const [statistics, setStatistics] = useState(null);
  const [myTournaments, setMyTournaments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  
  const { user } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    if (!user || user.role !== 'ADMIN') {
      navigate('/dashboard');
      return;
    }
    fetchAdminData();
  }, [user, navigate]);

  const fetchAdminData = async () => {
    try {
      const [statsResponse, tournamentsResponse] = await Promise.all([
        api.get('/api/tournaments/statistics'),
        api.get('/api/tournaments/my-tournaments')
      ]);
      
      setStatistics(statsResponse.data);
      setMyTournaments(tournamentsResponse.data.tournaments || []);
    } catch (error) {
      setError('Failed to load admin data');
      console.error('Error fetching admin data:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleDeleteTournament = async (tournamentId) => {
    if (!window.confirm('Are you sure you want to delete this tournament?')) {
      return;
    }

    try {
      await api.delete(`/api/tournaments/${tournamentId}`);
      setMyTournaments(prev => prev.filter(t => t.id !== tournamentId));
      // Refresh statistics
      const statsResponse = await api.get('/api/tournaments/statistics');
      setStatistics(statsResponse.data);
    } catch (error) {
      alert('Failed to delete tournament');
      console.error('Error deleting tournament:', error);
    }
  };

  if (loading) {
    return (
      <div className="container">
        <div style={{ textAlign: 'center', padding: '50px' }}>
          Loading admin dashboard...
        </div>
      </div>
    );
