import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import TournamentCard from '../components/TournamentCard';
import api from '../services/api';

const PopularTournaments = () => {
  const { user } = useAuth();
  const [popularTournaments, setPopularTournaments] = useState([]);
  const [myLikedTournaments, setMyLikedTournaments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [activeTab, setActiveTab] = useState('popular');

  useEffect(() => {
    fetchData();
  }, [user]);

  const fetchData = async () => {
    setLoading(true);
    setError('');

    try {
      // Fetch popular tournaments (available to all users)
      const popularResponse = await api.get('/api/tournaments/popular?limit=20');
      if (popularResponse.data.success) {
        setPopularTournaments(popularResponse.data.popularTournaments || []);
      }

      // Fetch user's liked tournaments (only for players)
      if (user?.role === 'PLAYER') {
        try {
          const likedResponse = await api.get('/api/tournaments/my-likes');
          if (likedResponse.data.success) {
            setMyLikedTournaments(likedResponse.data.likedTournaments || []);
          }
        } catch (likedError) {
          console.error('Failed to fetch liked tournaments:', likedError);
          // Don't show error for this, it's optional
        }
      }
    } catch (error) {
      console.error('Failed to fetch tournament data:', error);
      setError('Failed to load tournament data. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="container">
        <div style={{ textAlign: 'center', padding: '50px' }}>
          <div>Loading popular tournaments...</div>
        </div>
      </div>
    );
  }

  return (
    <div className="container">
      {/* Header */}
      <div style={{ marginBottom: '30px' }}>
        <h1>Tournament Popularity</h1>
        <p>Discover the most loved tournaments by the community</p>
      </div>

      {/* Navigation Tabs */}
