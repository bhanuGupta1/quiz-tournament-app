// OpenTDB API service (fallback - mainly handled by backend)
const OPENTDB_BASE_URL = 'https://opentdb.com/api.php';

// Decode HTML entities
export const decodeHtml = (html) => {
  const txt = document.createElement('textarea');
  txt.innerHTML = html;
  return txt.value;
};

// Category mapping (OpenTDB category IDs)
export const CATEGORIES = {
  'General Knowledge': 9,
  'Entertainment: Books': 10,
  'Entertainment: Film': 11,
  'Entertainment: Music': 12,
  'Entertainment: Musicals & Theatres': 13,
  'Entertainment: Television': 14,
  'Entertainment: Video Games': 15,
  'Entertainment: Board Games': 16,
  'Science & Nature': 17,
  'Science: Computers': 18,
  'Science: Mathematics': 19,
  'Mythology': 20,
  'Sports': 21,
  'Geography': 22,
  'History': 23,
  'Politics': 24,
  'Art': 25,
  'Celebrities': 26,
  'Animals': 27,
  'Vehicles': 28,
  'Entertainment: Comics': 29,
  'Science: Gadgets': 30,
  'Entertainment: Japanese Anime & Manga': 31,
  'Entertainment: Cartoon & Animations': 32
};

// Difficulty levels
export const DIFFICULTIES = {
  'easy': 'easy',
  'medium': 'medium', 
  'hard': 'hard'
};

// Fetch questions from OpenTDB (fallback function)
export const fetchQuestionsFromOpenTDB = async (amount = 10, category = null, difficulty = null) => {
  try {
    let url = `${OPENTDB_BASE_URL}?amount=${amount}&type=multiple`;
    
    if (category && CATEGORIES[category]) {
      url += `&category=${CATEGORIES[category]}`;
    }
    
    if (difficulty && DIFFICULTIES[difficulty]) {
      url += `&difficulty=${difficulty}`;
