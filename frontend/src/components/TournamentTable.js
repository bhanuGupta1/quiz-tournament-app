import React, { useState } from 'react';
import './TournamentTable.css';

const TournamentTable = ({ 
  tournaments, 
  onEdit, 
  onDelete, 
  onViewQuestions,
  onViewDetails 
}) => {
  const [sortField, setSortField] = useState('name');
  const [sortDirection, setSortDirection] = useState('asc');

  const handleSort = (field) => {
    if (sortField === field) {
      setSortDirection(sortDirection === 'asc' ? 'desc' : 'asc');
    } else {
      setSortField(field);
      setSortDirection('asc');
    }
  };

  const sortedTournaments = [...tournaments].sort((a, b) => {
    let aValue = a[sortField];
    let bValue = b[sortField];

    // Handle nested creator field
    if (sortField === 'creator') {
      aValue = a.createdBy?.username || '';
      bValue = b.createdBy?.username || '';
    }

    // Handle date fields
    if (sortField === 'startDate' || sortField === 'endDate') {
      aValue = new Date(aValue);
      bValue = new Date(bValue);
    }

    if (aValue < bValue) {
      return sortDirection === 'asc' ? -1 : 1;
    }
    if (aValue > bValue) {
      return sortDirection === 'asc' ? 1 : -1;
    }
    return 0;
  });

  const getSortIcon = (field) => {
    if (sortField !== field) return '↕️';
    return sortDirection === 'asc' ? '↑' : '↓';
  };

  const getStatusBadge = (status) => {
    const statusColors = {
      'upcoming': '#28a745',
      'ongoing': '#ffc107',
      'past': '#6c757d'
    };

    return (
      <span 
        style={{
          padding: '4px 8px',
          borderRadius: '12px',
          fontSize: '12px',
          fontWeight: 'bold',
          color: 'white',
          backgroundColor: statusColors[status.toLowerCase()] || '#007bff'
        }}
      >
        {status}
      </span>
    );
  };

  if (tournaments.length === 0) {
    return (
      <div className="tournament-table-empty">
        <p>No tournaments found matching your criteria.</p>
      </div>
    );
  }

  return (
    <div className="tournament-table-container">
      <div className="tournament-table-wrapper">
        <table className="tournament-table">
          <thead>
