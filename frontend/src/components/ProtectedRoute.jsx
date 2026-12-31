import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const ProtectedRoute = ({ children }) => {
  const { isAuthenticated, loading } = useAuth();

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-canvas text-accent">
        <div className="flex flex-col items-center gap-3">
          <div className="w-9 h-9 border-3 border-accent border-t-transparent rounded-full animate-spin" style={{ borderWidth: '3px' }} />
          <p className="text-ink-muted text-sm font-medium">Loading MyMotivator...</p>
        </div>
      </div>
    );
  }

  return isAuthenticated ? children : <Navigate to="/login" replace />;
};

export default ProtectedRoute;
