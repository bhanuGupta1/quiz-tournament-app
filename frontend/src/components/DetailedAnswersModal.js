import React, { useState, useEffect } from 'react';
import Modal from './Modal';
import api from '../services/api';

const DetailedAnswersModal = ({ 
  isOpen, 
  onClose, 
  tournament 
}) => {
  const [answerData, setAnswerData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [selectedUser, setSelectedUser] = useState('all');

  useEffect(() => {
    if (isOpen && tournament) {
      fetchDetailedAnswers();
    }
  }, [isOpen, tournament]);

  const fetchDetailedAnswers = async () => {
    setLoading(true);
    setError('');
    
    try {
      const response = await api.get(`/api/tournaments/${tournament.id}/detailed-answers`);
      
      if (response.data.success) {
        setAnswerData(response.data);
      } else {
        setError(response.data.error || 'Failed to load detailed answers');
      }
    } catch (error) {
      if (error.response?.status === 401) {
        setError('You are not authorized to view detailed answers. Please login as admin.');
      } else if (error.response?.status === 403) {
        setError('Access denied. Admin privileges required.');
      } else {
        setError(error.response?.data?.error || 'Failed to load detailed answers');
      }
    } finally {
      setLoading(false);
    }
  };

  const getAnswerStyle = (isCorrect) => {
    return {
      padding: '8px 12px',
      margin: '4px 0',
      borderRadius: '4px',
      backgroundColor: isCorrect ? '#d4edda' : '#f8d7da',
      border: isCorrect ? '1px solid #c3e6cb' : '1px solid #f5c6cb',
      color: isCorrect ? '#155724' : '#721c24'
    };
  };

  const filteredUsers = selectedUser === 'all' 
    ? Object.keys(answerData?.answersByUser || {})
    : [selectedUser];

  return (
    <Modal 
      isOpen={isOpen} 
      onClose={onClose} 
      title={`Detailed Answers: ${tournament?.name || 'Tournament'}`}
      size="large"
    >
      {loading && (
        <div style={{ textAlign: 'center', padding: '40px' }}>
          <div>Loading detailed answers...</div>
        </div>
      )}

      {error && (
        <div style={{ 
          background: '#f8d7da', 
          color: '#721c24', 
