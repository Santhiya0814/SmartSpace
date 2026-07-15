import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { Box, Typography } from '@mui/material';

import Navbar from './components/layout/Navbar';
import Home from './pages/Home';
import Login from './pages/Login';
import Register from './pages/Register';
import Dashboard from './pages/Dashboard';
import DashboardLayout from './components/layout/DashboardLayout';
import RecommendationForm   from './pages/recommendation/RecommendationForm';
import RecommendationResult from './pages/recommendation/RecommendationResult';
import SessionExpiredBanner from './components/SessionExpiredBanner';
import SavedDesigns         from './pages/saved/SavedDesigns';
import UserProfile          from './pages/profile/UserProfile';

const Admin = () => <Box p={4}><h1>Admin Dashboard</h1></Box>;

function App() {
  return (
    <Router>
      {/* Global session-expired banner — listens for 401 events from axiosInstance */}
      <SessionExpiredBanner />
      <Box sx={{ minHeight: '100vh', display: 'flex', flexDirection: 'column' }}>
        <Box sx={{ flexGrow: 1, display: 'flex', flexDirection: 'column' }}>
          <Routes>
            <Route path="/" element={<><Navbar /><Box sx={{ flexGrow: 1 }}><Home /></Box></>} />
            <Route path="/login" element={<><Navbar /><Box sx={{ flexGrow: 1 }}><Login /></Box></>} />
            <Route path="/register" element={<><Navbar /><Box sx={{ flexGrow: 1 }}><Register /></Box></>} />
            
            {/* Protected Dashboard Routes */}
            <Route path="/dashboard" element={<DashboardLayout />}>
              <Route index element={<Dashboard />} />
              {/* Placeholders for inner routes */}
              <Route path="recommend" element={<RecommendationForm />} />
              <Route path="recommend/result" element={<RecommendationResult />} />
              <Route path="saved"   element={<SavedDesigns />} />
              <Route path="history" element={<Box sx={{ p: 2 }}><Typography variant="h5">Recommendation History</Typography><Typography color="text.secondary" sx={{ mt: 1 }}>Coming soon.</Typography></Box>} />
              <Route path="profile" element={<UserProfile />} />
            </Route>
            
            <Route path="/admin" element={<Admin />} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </Box>
      </Box>
    </Router>
  );
}

export default App;
