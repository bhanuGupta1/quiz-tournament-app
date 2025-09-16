import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import TournamentModal from '../components/TournamentModal';
import TournamentQuestionsModal from '../components/TournamentQuestionsModal';
import DetailedAnswersModal from '../components/DetailedAnswersModal';
import api from '../services/api';

const ProfessionalAdminDashboard = () => {
  const [activeTab, setActiveTab] = useState('overview');
  const [statistics, setStatistics] = useState(null);
  const [tournaments, setTournaments] = useState([]);
  const [popularTournaments, setPopularTournaments] = useState([]);
  const [recentResults, setRecentResults] = useState([]);
  const [systemHealth, setSystemHealth] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  
  // Modal states
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showEditModal, setShowEditModal] = useState(false);
  const [showQuestionsModal, setShowQuestionsModal] = useState(false);
  const [showAnswersModal, setShowAnswersModal] = useState(false);
  const [selectedTournament, setSelectedTournament] = useState(null);
  
  const { user } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    if (!user || user.role !== 'ADMIN') {
      navigate('/dashboard');
      return;
    }
    fetchAllData();
  }, [user, navigate]);

  const fetchAllData = async () => {
    setLoading(true);
    try {
      const [
        statsResponse,
        tournamentsResponse,
        popularResponse,
        healthResponse
      ] = await Promise.all([
        api.get('/api/tournaments/statistics'),
        api.get('/api/tournaments'),
        api.get('/api/tournaments/popular?limit=5'),
        api.get('/api/tournaments/health')
      ]);
      
      setStatistics(statsResponse.data);
      setTournaments(tournamentsResponse.data.tournaments || []);
      setPopularTournaments(popularResponse.data.popularTournaments || []);
      setSystemHealth(healthResponse.data);

      // Fetch recent results for active tournaments
      if (tournamentsResponse.data.tournaments?.length > 0) {
        const resultsPromises = tournamentsResponse.data.tournaments
          .slice(0, 3)
          .map(t => api.get(`/api/tournaments/${t.id}/enhanced-scores`).catch(() => null));
        
        const resultsResponses = await Promise.all(resultsPromises);
        const validResults = resultsResponses
          .filter(r => r && r.data.success)
          .flatMap(r => r.data.scores.slice(0, 5));
        
        setRecentResults(validResults);
      }
    } catch (error) {
      console.error('Failed to load admin data:', error);
      setError('Failed to load dashboard data');
    } finally {
      setLoading(false);
    }
  };

  const handleDeleteTournament = async (tournamentId) => {
    if (!window.confirm('Are you sure you want to delete this tournament? This action cannot be undone.')) {
      return;
    }

    try {
      await api.delete(`/api/tournaments/${tournamentId}`);
      setTournaments(prev => prev.filter(t => t.id !== tournamentId));
      await fetchAllData(); // Refresh all data
      alert('Tournament deleted successfully');
    } catch (error) {
      console.error('Failed to delete tournament:', error);
      alert('Failed to delete tournament. Please try again.');
    }
  };

  const handleEditTournament = (tournament) => {
    setSelectedTournament(tournament);
    setShowEditModal(true);
  };

  const handleViewQuestions = (tournament) => {
    setSelectedTournament(tournament);
    setShowQuestionsModal(true);
  };

  const handleViewAnswers = (tournament) => {
    setSelectedTournament(tournament);
    setShowAnswersModal(true);
  };

  const handleModalSuccess = () => {
    fetchAllData(); // Refresh all data after any changes
  };

  if (loading) {
    return (
      <div className="container">
        <div style={{ 
          display: 'flex', 
          justifyContent: 'center', 
          alignItems: 'center', 
          height: '60vh',
          flexDirection: 'column'
        }}>
          <div style={{ 
            width: '50px', 
            height: '50px', 
            border: '4px solid #f3f3f3',
            borderTop: '4px solid #007bff',
            borderRadius: '50%',
            animation: 'spin 1s linear infinite',
            marginBottom: '20px'
          }}></div>
          <h3>Loading Admin Dashboard...</h3>
        </div>
      </div>
    );
  }

  const renderOverviewTab = () => (
    <div>
      {/* System Health Status */}
      {systemHealth && (
        <div className="card" style={{ marginBottom: '30px', border: '2px solid #28a745' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '15px' }}>
            <div style={{ fontSize: '2rem' }}>🟢</div>
            <div>
              <h3 style={{ margin: 0, color: '#28a745' }}>System Status: Operational</h3>
              <p style={{ margin: 0, color: '#6c757d' }}>
                All services running normally • Last updated: {new Date().toLocaleTimeString()}
              </p>
            </div>
          </div>
        </div>
      )}

      {/* Key Metrics */}
      {statistics && (
        <div className="card" style={{ marginBottom: '30px' }}>
          <h3 style={{ marginBottom: '20px' }}>📊 System Overview</h3>
          <div style={{ 
            display: 'grid', 
            gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', 
