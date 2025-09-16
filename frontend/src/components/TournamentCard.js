import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const TournamentCard = ({ 
  tournament, 
  onViewMyAnswers,
  isCompleted = false,
  showLikeButton = true
}) => {
  const { user } = useAuth();
  const [liked, setLiked] = useState(false);
  const [likeCount, setLikeCount] = useState(0);
  const [likeLoading, setLikeLoading] = useState(false);
  const [likeEligible, setLikeEligible] = useState(false);

  // Fetch like status when component mounts
  useEffect(() => {
    const fetchLikeStatus = async () => {
      if (!tournament?.id || user?.role !== 'PLAYER') return;

      try {
        // Get like status
        const statusResponse = await api.get(`/api/tournaments/${tournament.id}/like-status`);
        if (statusResponse.data.success) {
          setLiked(statusResponse.data.userLiked);
          setLikeCount(statusResponse.data.totalLikes);
        }

        // Check like eligibility
        const eligibilityResponse = await api.get(`/api/tournaments/${tournament.id}/like-eligibility`);
        if (eligibilityResponse.data.success) {
          setLikeEligible(eligibilityResponse.data.canLike);
        }
      } catch (error) {
        console.error('Failed to fetch like status:', error);
        // Don't show error to user, just use default values
      }
    };

    fetchLikeStatus();
  }, [tournament?.id, user?.role]);

  const handleLikeToggle = async () => {
    if (!tournament?.id || user?.role !== 'PLAYER' || likeLoading) return;

    setLikeLoading(true);
    try {
      // Use the toggle endpoint
      const response = await api.put(`/api/tournaments/${tournament.id}/like`);
      
      if (response.data.success) {
        setLiked(response.data.userLiked);
        setLikeCount(response.data.totalLikes);
        
        // Show success message
        const action = response.data.action || (response.data.userLiked ? 'liked' : 'unliked');
        console.log(`Tournament ${action} successfully!`);
      }
    } catch (error) {
      console.error('Failed to toggle like:', error);
      
      // Show user-friendly error message
      if (error.response?.status === 403) {
        alert('You need to complete this tournament before you can like it.');
      } else if (error.response?.status === 401) {
        alert('Please log in to like tournaments.');
      } else {
        alert('Failed to update like status. Please try again.');
      }
    } finally {
      setLikeLoading(false);
    }
  };

  const getStatusColor = (status) => {
    switch (status?.toLowerCase()) {
      case 'ongoing': return '#28a745';
      case 'upcoming': return '#ffc107';
      case 'past': return '#6c757d';
