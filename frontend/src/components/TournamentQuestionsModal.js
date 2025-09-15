import React, { useState, useEffect } from 'react';
import Modal from './Modal';
import api from '../services/api';

const TournamentQuestionsModal = ({ 
  isOpen, 
  onClose, 
  tournament 
}) => {
  const [questions, setQuestions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (isOpen && tournament) {
      fetchQuestions();
    }
  }, [isOpen, tournament]);

  const fetchQuestions = async () => {
    setLoading(true);
    setError('');
    
    try {
      const response = await api.get(`/api/tournaments/${tournament.id}/questions/admin`);
      
      if (response.data.success) {
        setQuestions(response.data.questions || []);
      } else {
        setError(response.data.error || 'Failed to load questions');
      }
    } catch (error) {
      if (error.response?.status === 401) {
        setError('You are not authorized to view questions. Please login as admin.');
      } else if (error.response?.status === 403) {
        setError('Access denied. Admin privileges required.');
      } else {
        setError(error.response?.data?.error || 'Failed to load tournament questions');
      }
    } finally {
      setLoading(false);
    }
  };

  const getAnswerStyle = (answer, correctAnswer) => {
    return {
      padding: '8px 12px',
      margin: '4px 0',
      borderRadius: '4px',
      backgroundColor: answer === correctAnswer ? '#d4edda' : '#f8f9fa',
      border: answer === correctAnswer ? '1px solid #c3e6cb' : '1px solid #e9ecef',
      color: answer === correctAnswer ? '#155724' : '#495057'
    };
  };

  return (
    <Modal 
      isOpen={isOpen} 
      onClose={onClose} 
      title={`Questions: ${tournament?.name || 'Tournament'}`}
      size="large"
    >
      {loading && (
        <div style={{ textAlign: 'center', padding: '40px' }}>
