import React, { useState, useEffect } from 'react';
import Modal from './Modal';
import api from '../services/api';

const MyAnswersModal = ({ 
  isOpen, 
  onClose, 
  tournament 
}) => {
  const [answerData, setAnswerData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (isOpen && tournament) {
      fetchMyAnswers();
    }
  }, [isOpen, tournament]);

  const fetchMyAnswers = async () => {
    setLoading(true);
    setError('');
    
    try {
      const response = await api.get(`/api/tournaments/${tournament.id}/my-answers`);
      
      if (response.data.success) {
        setAnswerData(response.data);
      } else {
        setError(response.data.error || 'Failed to load your answers');
      }
    } catch (error) {
      if (error.response?.status === 401) {
        setError('You are not authorized to view these answers. Please login.');
      } else if (error.response?.status === 400) {
        setError(error.response?.data?.error || 'You have not completed this tournament yet.');
      } else {
        setError(error.response?.data?.error || 'Failed to load your answers');
      }
    } finally {
      setLoading(false);
    }
  };

  const getAnswerStyle = (isCorrect) => {
    return {
      padding: '10px 15px',
      margin: '8px 0',
      borderRadius: '6px',
      backgroundColor: isCorrect ? '#d4edda' : '#f8d7da',
      border: isCorrect ? '2px solid #c3e6cb' : '2px solid #f5c6cb',
      color: isCorrect ? '#155724' : '#721c24',
      fontWeight: '500'
    };
  };

  const getScoreColor = (percentage) => {
    if (percentage >= 80) return '#28a745'; // Green
    if (percentage >= 60) return '#ffc107'; // Yellow
    return '#dc3545'; // Red
  };

  return (
    <Modal 
      isOpen={isOpen} 
      onClose={onClose} 
      title={`My Quiz Review: ${tournament?.name || 'Tournament'}`}
      size="large"
    >
      {loading && (
        <div style={{ textAlign: 'center', padding: '40px' }}>
          <div>Loading your answers...</div>
        </div>
      )}

      {error && (
        <div style={{ 
          background: '#f8d7da', 
          color: '#721c24', 
          padding: '15px', 
          borderRadius: '6px', 
          marginBottom: '20px',
          textAlign: 'center'
        }}>
          {error}
        </div>
      )}

      {!loading && !error && answerData && (
        <div>
          {/* Quiz Summary */}
          <div style={{ 
            marginBottom: '25px', 
            padding: '20px', 
            backgroundColor: '#e7f3ff', 
            borderRadius: '8px',
            border: '1px solid #b3d9ff'
          }}>
            <h4 style={{ margin: '0 0 15px 0', color: '#0066cc' }}>
              📊 Your Performance Summary
            </h4>
            
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '15px' }}>
              <div>
                <strong>Tournament:</strong> {answerData.tournament.name}<br />
                <strong>Category:</strong> {answerData.tournament.category}<br />
                <strong>Difficulty:</strong> {answerData.tournament.difficulty}
              </div>
              
              {answerData.quizResult && (
                <div>
                  <strong>Your Score:</strong> {answerData.correctAnswers}/{answerData.totalQuestions}<br />
                  <strong>Percentage:</strong> 
                  <span style={{ 
                    color: getScoreColor(answerData.quizResult.percentage),
                    fontWeight: 'bold',
                    marginLeft: '5px'
                  }}>
                    {answerData.quizResult.percentage.toFixed(1)}%
                  </span><br />
                  <strong>Result:</strong> 
                  <span style={{ 
                    color: answerData.quizResult.passed ? '#28a745' : '#dc3545',
                    fontWeight: 'bold',
                    marginLeft: '5px'
                  }}>
                    {answerData.quizResult.passed ? '✅ PASSED' : '❌ FAILED'}
                  </span>
                </div>
              )}
            </div>

            {answerData.quizResult && (
              <div style={{ 
                marginTop: '15px', 
                padding: '10px', 
                backgroundColor: answerData.quizResult.passed ? '#d4edda' : '#f8d7da',
