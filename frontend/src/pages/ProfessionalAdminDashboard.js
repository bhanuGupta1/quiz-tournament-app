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
