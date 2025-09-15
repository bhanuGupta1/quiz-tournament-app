import React, { useState, useEffect } from 'react';
import Modal from './Modal';
import api from '../services/api';

const TournamentModal = ({ 
  isOpen, 
  onClose, 
  onSuccess, 
  tournament = null, // null for create, tournament object for update
  mode = 'create' // 'create' or 'update'
}) => {
  const [formData, setFormData] = useState({
    creator: '',
    name: '',
    category: '',
    difficulty: '',
    startDate: '',
    endDate: '',
    minPassingScore: 70
  });
  const [loading, setLoading] = useState(false);
  const [errors, setErrors] = useState({});

  // Initialize form data when modal opens or tournament changes
  useEffect(() => {
    if (isOpen) {
      if (mode === 'update' && tournament) {
        setFormData({
          creator: tournament.createdBy?.username || '',
          name: tournament.name || '',
          category: tournament.category || '',
          difficulty: tournament.difficulty || '',
          startDate: tournament.startDate ? tournament.startDate.split('T')[0] : '',
          endDate: tournament.endDate ? tournament.endDate.split('T')[0] : '',
          minPassingScore: tournament.minPassingScore || 70
        });
      } else {
        // Reset form for create mode
        setFormData({
          creator: '',
          name: '',
          category: '',
          difficulty: '',
          startDate: '',
          endDate: '',
          minPassingScore: 70
        });
      }
      setErrors({});
    }
  }, [isOpen, tournament, mode]);

  const validateForm = () => {
    const newErrors = {};

    // Creator validation - Assessment Requirement
    if (!formData.creator.trim()) {
      newErrors.creator = 'Creator field is required and cannot be blank';
    }

    // Name validation
    if (!formData.name.trim()) {
      newErrors.name = 'Tournament name is required';
    } else if (formData.name.length > 100) {
      newErrors.name = 'Tournament name must be less than 100 characters';
    }

    // Category validation
    if (!formData.category) {
      newErrors.category = 'Please select a category';
    }

    // Difficulty validation
    if (!formData.difficulty) {
      newErrors.difficulty = 'Please select a difficulty level';
    }

    // Date validation
    if (!formData.startDate) {
      newErrors.startDate = 'Start date is required';
    }

    if (!formData.endDate) {
      newErrors.endDate = 'End date is required';
    }

    if (formData.startDate && formData.endDate) {
