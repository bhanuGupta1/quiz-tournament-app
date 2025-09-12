import { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const TournamentResults = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  
  const [tournament, setTournament] = useState(null);
  const [results, setResults] = useState([]);
  const [statistics, setStatistics] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!user) {
      navigate('/login');
      return;
    }
    if (user.role !== 'ADMIN') {
      navigate('/dashboard');
      return;
    }
    fetchTournamentResults();
  }, [id, user, navigate]);

  const fetchTournamentResults = async () => {
    try {
      const response = await api.get(`/api/tournaments/${id}/results`);
      console.log('Tournament results response:', response.data);
      
      setTournament(response.data.tournament);
      setResults(response.data.results || []);
      setStatistics(response.data.statistics || {});
    } catch (error) {
      console.error('Failed to fetch tournament results:', error);
      setError('Failed to load tournament results. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleString();
  };

  const formatDuration = (seconds) => {
    if (!seconds) return 'N/A';
    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = seconds % 60;
    return `${minutes}m ${remainingSeconds}s`;
  };

  if (loading) {
    return (
      <div className="container">
        <div style={{ textAlign: 'center', padding: '50px' }}>
          <div className="loading-spinner" style={{ margin: '0 auto 20px' }}></div>
          <h3>Loading Tournament Results...</h3>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="container">
        <div className="card">
          <h2>Error Loading Results</h2>
          <p>{error}</p>
          <div style={{ display: 'flex', gap: '15px', marginTop: '20px' }}>
            <button onClick={fetchTournamentResults} className="btn btn-primary">
              Try Again
            </button>
            <button onClick={() => navigate('/admin/tournaments')} className="btn btn-secondary">
              Back to Tournaments
            </button>
          </div>
        </div>
      </div>
