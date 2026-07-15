import React from 'react';
import { AppBar, Toolbar, Typography, Button, Box, Container } from '@mui/material';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import HomeWorkIcon from '@mui/icons-material/HomeWork';

const Navbar = () => {
  const navigate = useNavigate();
  const location = useLocation();
  
  // Don't show login/register buttons on their respective pages for cleaner UI
  const isAuthPage = location.pathname === '/login' || location.pathname === '/register';

  return (
    <AppBar position="sticky" color="inherit" elevation={0} sx={{ borderBottom: '1px solid #e2e8f0', background: 'rgba(255, 255, 255, 0.9)', backdropFilter: 'blur(8px)' }}>
      <Container maxWidth="lg">
        <Toolbar disableGutters sx={{ justifyContent: 'space-between' }}>
          <Box 
            sx={{ display: 'flex', alignItems: 'center', cursor: 'pointer' }} 
            onClick={() => navigate('/')}
          >
            <HomeWorkIcon sx={{ color: 'primary.main', mr: 1, fontSize: 32 }} />
            <Typography variant="h5" component="div" sx={{ fontWeight: 700, color: 'text.primary', letterSpacing: '-0.5px' }}>
              Smart<Box component="span" sx={{ color: 'primary.main' }}>Space</Box>
            </Typography>
          </Box>

          {!isAuthPage && (
            <Box sx={{ display: 'flex', gap: 2 }}>
              <Button 
                component={Link} 
                to="/login" 
                variant="text" 
                color="inherit"
                sx={{ fontWeight: 600, color: 'text.secondary' }}
              >
                Log In
              </Button>
              <Button 
                component={Link} 
                to="/register" 
                variant="contained" 
                color="primary"
                disableElevation
              >
                Sign Up
              </Button>
            </Box>
          )}
        </Toolbar>
      </Container>
    </AppBar>
  );
};

export default Navbar;
