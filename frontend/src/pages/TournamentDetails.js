import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const TournamentDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  
  const [tournament, setTournament] = useState(null);
  const [eligibility, setEligibility] = useState(null);
  const [statistics, setStatistics] = useState(null);
  const [userResult, setUserResult] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!user) {
      navigate('/login');
      return;
    }
    fetchTournamentData();
  }, [id, user, navigate]);

  const fetchTournamentData = async () => {
    try {
      const tournamentResponse = await api.get(`/api/tournaments/${id}`);
      setTournament(tournamentResponse.data.tournament);

      // Fetch additional data for players
      if (user.role === 'PLAYER') {
        try {
          const eligibilityResponse = await api.get(`/api/participation/tournaments/${id}/eligibility`);
          setEligibility(eligibilityResponse.data);
        } catch (error) {
          console.log('Eligibility check failed:', error);
        }

        try {
          const resultResponse = await api.get(`/api/participation/tournaments/${id}/my-result`);
          setUserResult(resultResponse.data.result);
        } catch (error) {
          console.log('No previous result found');
        }
      }

      // Fetch statistics for everyone
      try {
        const statsResponse = await api.get(`/api/participation/tournaments/${id}/statistics`);
        setStatistics(statsResponse.data.statistics);
      } catch (error) {
        console.log('Statistics not available');
      }

    } catch (error) {
      setError('Failed to load tournament details');
      console.error('Error fetching tournament:', error);
    } finally {
      setLoading(false);
    }
  };

  const getStatusColor = (status) => {
    switch (status?.toLowerCase()) {
      case 'upcoming': return '#28a745';
      case 'ongoing': return '#ffc107';
      case 'past': return '#6c757d';
      default: return '#007bff';
    }
  };

  const canParticipate = () => {
    return user.role === 'PLAYER' && 
           eligibility?.eligible && 
           tournament?.status === 'ONGOING' &&
           !userResult;
  };

  if (loading) {
    return (
      <div className="container">
        <div style={{ textAlign: 'center', padding: '50px' }}>
          Loading tournament details...
        </div>
      </div>
    );
  }

  if (error || !tournament) {
    return (
      <div className="container">
        <div className="card">
          <h2>Tournament Not Found</h2>
          <p>{error || 'The tournament you are looking for does not exist.'}</p>
          <button onClick={() => navigate('/dashboard')} className="btn btn-primary">
            Back to Dashboard
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="container">
      {/* Tournament Header */}
      <div className="card" style={{ marginBottom: '30px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '20px' }}>
          <div>
            <h1 style={{ margin: 0, marginBottom: '10px' }}>{tournament.name}</h1>
            <div style={{ display: 'flex', gap: '15px', alignItems: 'center' }}>
              <span style={{ 
                padding: '6px 12px', 
                borderRadius: '6px', 
                fontSize: '14px', 
                fontWeight: 'bold',
                color: 'white',
                backgroundColor: getStatusColor(tournament.status)
              }}>
                {tournament.status}
              </span>
              <span>{tournament.category}</span>
              <span>{tournament.difficulty}</span>
            </div>
          </div>
          
          {canParticipate() && (
            <Link 
              to={`/tournament/${id}/quiz`} 
              className="btn btn-primary"
              style={{ fontSize: '18px', padding: '12px 24px' }}
            >
              Start Tournament
            </Link>
          )}
        </div>
