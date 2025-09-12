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
