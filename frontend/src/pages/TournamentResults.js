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
    );
  }

  if (!tournament) {
    return (
      <div className="container">
        <div className="card">
          <h2>Tournament not found</h2>
          <button onClick={() => navigate('/admin/tournaments')} className="btn btn-primary">
            Back to Tournaments
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="container">
      {/* Header */}
      <div style={{ marginBottom: '30px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
          <h1>📊 Tournament Results</h1>
          <div style={{ display: 'flex', gap: '10px' }}>
            <Link to={`/tournament/${id}`} className="btn btn-secondary">
              View Tournament
            </Link>
            <Link to="/admin/tournaments" className="btn btn-primary">
              Back to Tournaments
            </Link>
          </div>
        </div>
        
        {/* Tournament Info */}
        <div className="card" style={{ marginBottom: '20px' }}>
          <h2>{tournament.name}</h2>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '15px', marginTop: '15px' }}>
            <div>
              <strong>Category:</strong> {tournament.category}
            </div>
            <div>
              <strong>Difficulty:</strong> {tournament.difficulty?.charAt(0).toUpperCase() + tournament.difficulty?.slice(1)}
            </div>
            <div>
              <strong>Status:</strong> 
              <span style={{ 
                color: tournament.status === 'ONGOING' ? '#28a745' : 
                       tournament.status === 'UPCOMING' ? '#ffc107' : '#6c757d',
                marginLeft: '5px'
              }}>
                {tournament.status}
              </span>
            </div>
            <div>
              <strong>Pass Score:</strong> {tournament.minPassingScore}%
            </div>
          </div>
        </div>
      </div>

      {/* Statistics */}
      {statistics && (
        <div className="card" style={{ marginBottom: '30px' }}>
          <h3>📈 Statistics</h3>
          <div style={{ 
            display: 'grid', 
            gridTemplateColumns: 'repeat(auto-fit, minmax(150px, 1fr))', 
            gap: '20px', 
            marginTop: '20px' 
          }}>
            <div style={{ textAlign: 'center', padding: '20px', background: '#f8f9fa', borderRadius: '8px' }}>
              <div style={{ fontSize: '2rem', fontWeight: 'bold', color: '#007bff' }}>
                {statistics.totalParticipants}
              </div>
              <div>Total Participants</div>
            </div>
            <div style={{ textAlign: 'center', padding: '20px', background: '#f8f9fa', borderRadius: '8px' }}>
              <div style={{ fontSize: '2rem', fontWeight: 'bold', color: '#28a745' }}>
                {statistics.passedCount}
              </div>
              <div>Passed</div>
            </div>
            <div style={{ textAlign: 'center', padding: '20px', background: '#f8f9fa', borderRadius: '8px' }}>
