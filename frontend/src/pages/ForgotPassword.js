import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';

const ForgotPassword = () => {
  const [email, setEmail] = useState('');
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setMessage('');
    setLoading(true);

    try {
      const response = await api.post('/api/auth/forgot-password', { email });
      
      if (response.data.success) {
        setMessage('Password reset instructions have been sent to your email address.');
      } else {
        setError(response.data.error || 'Failed to send password reset email');
      }
    } catch (error) {
      if (error.response?.status === 404) {
        setError('No account found with that email address.');
      } else {
        setError(error.response?.data?.error || 'Failed to send password reset email');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container" style={{ maxWidth: '400px', marginTop: '50px' }}>
      <div className="card">
        <h2 style={{ textAlign: 'center', marginBottom: '30px' }}>Forgot Password</h2>
        
        <p style={{ textAlign: 'center', color: '#666', marginBottom: '30px' }}>
          Enter your email address and we'll send you instructions to reset your password.
        </p>

        {error && (
          <div style={{ 
            background: '#f8d7da', 
            color: '#721c24', 
            padding: '12px', 
            borderRadius: '4px', 
            marginBottom: '20px',
            textAlign: 'center'
          }}>
            {error}
          </div>
        )}

        {message && (
