# Project Structure & Organization

## Root Directory Layout
```
quiz-tournament-app/
├── backend/                 # Spring Boot backend application
├── frontend/                # React frontend application
├── .kiro/                   # Kiro IDE configuration and steering
├── docker-compose.yml       # Production deployment configuration
├── start-dev.bat           # Development environment startup script
└── README.md               # Project documentation
```

## Backend Structure (`backend/`)
```
backend/
├── src/main/java/com/quiztournament/quiz_backend/
│   ├── config/             # Configuration classes (Security, JWT, Swagger, etc.)
│   ├── controller/         # REST API controllers
│   ├── dto/               # Data Transfer Objects for API requests/responses
│   ├── entity/            # JPA entities (database models)
│   ├── repository/        # Spring Data JPA repositories
│   ├── service/           # Business logic layer
│   ├── util/              # Utility classes (JWT, Validation)
│   └── QuizBackendApplication.java  # Main Spring Boot application
├── src/main/resources/
│   ├── application.properties       # Development configuration
│   ├── application-prod.properties  # Production configuration
│   └── quiz_results_table.sql      # Database initialization
├── src/test/               # Test classes mirroring main structure
└── pom.xml                # Maven dependencies and build configuration
```

## Frontend Structure (`frontend/`)
```
frontend/
├── public/                 # Static assets and index.html
├── src/
│   ├── components/         # Reusable React components
│   │   ├── Header.js       # Navigation header component
│   │   ├── ErrorBoundary.js # Error handling wrapper
│   │   └── HealthCheck.js  # System health monitoring
│   ├── context/           # React Context providers
│   │   └── AuthContext.js  # Authentication state management
│   ├── pages/             # Page-level components (routes)
│   │   ├── Home.js         # Landing page
│   │   ├── Login.js        # User authentication
│   │   ├── Register.js     # User registration
│   │   ├── Dashboard.js    # Player dashboard
│   │   ├── AdminDashboard.js # Admin control panel
│   │   ├── CreateTournament.js # Tournament creation form
│   │   ├── ManageTournaments.js # Tournament management
│   │   ├── Quiz.js         # Quiz gameplay interface
│   │   └── [other pages]   # Additional page components
│   ├── services/          # API communication layer
│   │   ├── api.js          # Backend API client
│   │   └── opentdb.js      # OpenTDB API integration
│   ├── utils/             # Utility functions
│   │   ├── logger.js       # Logging utilities
│   │   └── validation.js   # Form validation helpers
│   ├── App.js             # Main application component
│   ├── App.css            # Global styles
