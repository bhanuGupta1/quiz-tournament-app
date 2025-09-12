import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const Leaderboard = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  
  const [tournament, setTournament] = useState(null);
  const [leaderboard, setLeaderboard] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [limit, setLimit] = useState(10);

  useEffect(() => {
    if (!user) {
      navigate('/login');
      return;
    }
    fetchLeaderboardData();
  }, [id, user, navigate, limit]);

  const fetchLeaderboardData = async () => {
    try {
      const [tournamentResponse, leaderboardResponse] = await Promise.all([
        api.get(`/api/tournaments/${id}`),
        api.get(`/api/participation/tournaments/${id}/leaderboard?limit=${limit}`)
      ]);
      
      setTournament(tournamentResponse.data.tournament);
      setLeaderboard(leaderboardResponse.data.leaderboard || []);
    } catch (error) {
      setError('Failed to load leaderboard data');
      console.error('Error fetching leaderboard:', error);
    } finally {
      setLoading(false);
    }
  };

  const getRankIcon = (rank) => {
    switch (rank) {
      case 1: return '🥇';
      case 2: return '🥈';
      case 3: return '🥉';
      default: return `#${rank}`;
    }
  };

  const getScoreColor = (percentage, passed) => {
    if (passed) return '#28a745';
    return '#dc3545';
  };

  if (loading) {
    return (
      <div className="container">
        <div style={{ textAlign: 'center', padding: '50px' }}>
          Loading leaderboard...
        </div>
      </div>
    );
  }

  if (error || !tournament) {
    return (
      <div className="container">
        <div className="card">
          <h2>Leaderboard Not Available</h2>
          <p>{error || 'Unable to load leaderboard for this tournament.'}</p>
          <button onClick={() => navigate('/dashboard')} className="btn btn-primary">
            Back to Dashboard
          </button>
        </div>
      </div>
    );
  }

