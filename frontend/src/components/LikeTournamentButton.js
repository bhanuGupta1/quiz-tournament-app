import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const LikeTournamentButton = ({ 
  tournamentId, 
  size = 'normal', // 'small', 'normal', 'large'
  showCount = true,
  className = '',
  style = {}
}) => {
  const { user } = useAuth();
  const [liked, setLiked] = useState(false);
  const [likeCount, setLikeCount] = useState(0);
  const [loading, setLoading] = useState(false);
  const [eligible, setEligible] = useState(false);

  useEffect(() => {
    const fetchLikeStatus = async () => {
      if (!tournamentId || user?.role !== 'PLAYER') return;

      try {
        // Get current like status
        const statusResponse = await api.get(`/api/tournaments/${tournamentId}/like-status`);
        if (statusResponse.data.success) {
          setLiked(statusResponse.data.userLiked);
          setLikeCount(statusResponse.data.totalLikes);
        }

        // Check if user can like this tournament
        const eligibilityResponse = await api.get(`/api/tournaments/${tournamentId}/like-eligibility`);
        if (eligibilityResponse.data.success) {
          setEligible(eligibilityResponse.data.canLike);
        }
      } catch (error) {
        console.error('Failed to fetch like status:', error);
      }
    };

    fetchLikeStatus();
  }, [tournamentId, user?.role]);

  const handleToggleLike = async () => {
    if (!tournamentId || user?.role !== 'PLAYER' || loading) return;

    setLoading(true);
    try {
      const response = await api.put(`/api/tournaments/${tournamentId}/like`);
      
      if (response.data.success) {
        setLiked(response.data.userLiked);
        setLikeCount(response.data.totalLikes);
      }
    } catch (error) {
      console.error('Failed to toggle like:', error);
      
      // Show appropriate error message
      if (error.response?.status === 403) {
        alert('You need to complete this tournament before you can like it.');
      } else {
        alert('Failed to update like status. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  // Don't render for non-players
