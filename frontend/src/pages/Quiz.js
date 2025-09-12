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

  const handleNextQuestion = async () => {
    if (!selectedAnswer && timeLeft > 0) {
      return; // Don't proceed without an answer unless time is up
    }

    setSubmittingAnswer(true);
    
    try {
      // Submit the answer to the backend
      const answerToSubmit = selectedAnswer || ''; // Empty string if time ran out
      await api.post(`/api/tournaments/${id}/questions/${currentQuestion + 1}/answer`, {
        answer: answerToSubmit
      });

      // Move to next question or complete quiz
      if (currentQuestion + 1 < questions.length) {
        setCurrentQuestion(currentQuestion + 1);
        setSelectedAnswer('');
        setTimeLeft(30);
      } else {
        await completeQuiz();
      }
    } catch (error) {
      setError('Failed to submit answer. Please try again.');
      console.error('Error submitting answer:', error);
    } finally {
      setSubmittingAnswer(false);
    }
  };

  const completeQuiz = async () => {
    try {
      // Complete the quiz and get final results
      const response = await api.post(`/api/tournaments/${id}/complete`);
      
      // Validate response data
      if (!response.data) {
        throw new Error('No response data received');
      }
      
      console.log('Quiz completion response:', response.data);
      setQuizResults(response.data);
      setQuizCompleted(true);
    } catch (error) {
      console.error('Error completing quiz:', error);
      
      // Create a fallback result if the API fails
      const fallbackResult = {
        score: 0,
        totalQuestions: questions.length,
        percentage: 0,
        passed: false,
        message: 'Quiz completed but unable to retrieve detailed results. Please check with an administrator.',
        answerHistory: []
      };
      
      setQuizResults(fallbackResult);
      setQuizCompleted(true);
      setError('Warning: Quiz completed but there was an issue retrieving your detailed results.');
    }
  };

  if (loading) {
    return (
      <div className="container">
        <div style={{ textAlign: 'center', padding: '50px' }}>
          <div className="loading-spinner" style={{ margin: '0 auto 20px' }}></div>
          <h3>Loading Quiz Questions...</h3>
          <p>Fetching questions from OpenTDB API</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="container">
        <div className="card">
          <h2>Error Loading Quiz</h2>
          <p>{error}</p>
          <div style={{ display: 'flex', gap: '15px', marginTop: '20px', flexWrap: 'wrap' }}>
            <button 
              onClick={() => {
                setError('');
                setLoading(true);
                startQuiz();
              }} 
              className="btn btn-primary"
            >
              Try Again
            </button>
            <button 
              onClick={async () => {
                try {
                  const response = await api.get(`/api/tournaments/questions/health`);
                  alert(`API Health: ${JSON.stringify(response.data, null, 2)}`);
                } catch (err) {
                  alert(`API Error: ${err.message}`);
                }
              }} 
              className="btn btn-info"
              style={{ backgroundColor: '#17a2b8', color: 'white', border: '1px solid #17a2b8' }}
            >
              Test API
            </button>
            <button onClick={() => navigate('/dashboard')} className="btn btn-secondary">
              Back to Dashboard
            </button>
          </div>
        </div>
      </div>
    );
  }

  if (!tournament && !loading) {
    return (
      <div className="container">
        <div className="card">
          <h2>Tournament not found</h2>
          <button onClick={() => navigate('/dashboard')} className="btn btn-primary">
            Back to Dashboard
          </button>
        </div>
      </div>
    );
  }

  if (quizCompleted) {
    // Handle case where quiz is completed but no results yet
    if (!quizResults) {
      return (
        <div className="container">
          <div style={{ textAlign: 'center', padding: '50px' }}>
            <div className="loading-spinner" style={{ margin: '0 auto 20px' }}></div>
            <h3>Processing Your Results...</h3>
            <p>Please wait while we calculate your final score.</p>
          </div>
        </div>
      );
    }
    // Ensure we have valid score data
    const score = quizResults.score || 0;
    const totalQuestions = quizResults.totalQuestions || questions.length || 0;
    const percentage = quizResults.percentage || (totalQuestions > 0 ? Math.round((score / totalQuestions) * 100) : 0);
    const passed = quizResults.passed !== undefined ? quizResults.passed : false;
    
    return (
      <div className="container">
        <div className="results">
          <h2>🎯 Quiz Completed!</h2>
          <div className="score">{percentage}%</div>
          <p>
