import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const Quiz = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  
  const [tournament, setTournament] = useState(null);
  const [questions, setQuestions] = useState([]);
  const [currentQuestion, setCurrentQuestion] = useState(0);
  const [selectedAnswer, setSelectedAnswer] = useState('');
  const [timeLeft, setTimeLeft] = useState(30);
  const [quizCompleted, setQuizCompleted] = useState(false);
  const [quizResults, setQuizResults] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [submittingAnswer, setSubmittingAnswer] = useState(false);

  useEffect(() => {
    if (!user) {
      navigate('/login');
      return;
    }
    if (user.role !== 'PLAYER') {
      navigate('/dashboard');
      return;
    }
    startQuiz();
  }, [id, user, navigate]);

  useEffect(() => {
    if (questions.length > 0 && !quizCompleted && timeLeft > 0) {
      const timer = setTimeout(() => {
        setTimeLeft(timeLeft - 1);
      }, 1000);
      return () => clearTimeout(timer);
    } else if (timeLeft === 0 && !quizCompleted && questions.length > 0) {
      handleNextQuestion();
    }
  }, [timeLeft, questions, quizCompleted]);

  const startQuiz = async () => {
    try {
      // Get tournament details first
      const tournamentResponse = await api.get(`/api/tournaments/${id}`);
      setTournament(tournamentResponse.data.tournament);

      // Get all questions for the tournament (OpenTDB powered)
      const questionsResponse = await api.get(`/api/tournaments/${id}/questions`);
      const questions = questionsResponse.data.questions || [];
      
      if (questions.length === 0) {
        throw new Error('No questions available for this tournament. The OpenTDB API might be down or the tournament has no questions configured.');
      }
      
      setQuestions(questions);
      setTimeLeft(30);
    } catch (error) {
      if (error.response?.status === 403) {
        setError('You are not authorized to take this quiz. Please login as a player.');
      } else if (error.response?.status === 404) {
        setError('Tournament not found or no questions available.');
      } else {
        setError('Failed to load quiz questions. The OpenTDB API might be temporarily unavailable.');
      }
      console.error('Error starting quiz:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleAnswerSelect = (answer) => {
    setSelectedAnswer(answer);
  };
