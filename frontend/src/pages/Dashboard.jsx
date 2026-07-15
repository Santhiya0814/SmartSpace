import React from 'react';
import { Box, Typography, Grid, Card, CardContent, CardActionArea, Avatar } from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';

import AutoAwesomeIcon from '@mui/icons-material/AutoAwesome';
import FavoriteIcon from '@mui/icons-material/Favorite';
import HistoryIcon from '@mui/icons-material/History';
import PersonIcon from '@mui/icons-material/Person';

const fadeInUp = {
  hidden: { opacity: 0, y: 20 },
  visible: { opacity: 1, y: 0, transition: { duration: 0.5, ease: 'easeOut' } }
};

const staggerContainer = {
  hidden: { opacity: 0 },
  visible: {
    opacity: 1,
    transition: { staggerChildren: 0.1 }
  }
};

const Dashboard = () => {
  const navigate = useNavigate();
  // Using mock data for now
  const user = JSON.parse(localStorage.getItem('user')) || { name: 'John Doe' };
  
  // Extract first name for welcome message
  const firstName = user.name ? user.name.split(' ')[0] : 'User';

  const actionCards = [
    {
      title: 'Generate Floor Plan',
      description: 'Enter your plot dimensions to get AI recommendations',
      icon: <AutoAwesomeIcon sx={{ fontSize: 40, color: 'primary.main' }} />,
      path: '/dashboard/recommend',
      color: 'primary.50'
    },
    {
      title: 'Saved Designs',
      description: 'View the floor plans you have bookmarked',
      icon: <FavoriteIcon sx={{ fontSize: 40, color: 'error.main' }} />,
      path: '/dashboard/saved',
      color: '#fee2e2' // light red/error
    },
    {
      title: 'Recommendation History',
      description: 'Review your past floor plan generation requests',
      icon: <HistoryIcon sx={{ fontSize: 40, color: 'secondary.main' }} />,
      path: '/dashboard/history',
      color: '#d1fae5' // emerald 100
    },
    {
      title: 'Profile Settings',
      description: 'Update your personal information and preferences',
      icon: <PersonIcon sx={{ fontSize: 40, color: 'info.main' }} />,
      path: '/dashboard/profile',
      color: '#dbeafe' // blue 100
    }
  ];

  return (
    <Box>
      <motion.div initial="hidden" animate="visible" variants={staggerContainer}>
        
        {/* Welcome Section */}
        <motion.div variants={fadeInUp}>
          <Box sx={{ mb: 5 }}>
            <Typography variant="h3" sx={{ fontWeight: 700, mb: 1 }}>
              Welcome back, {firstName}! 👋
            </Typography>
            <Typography variant="subtitle1" color="text.secondary">
              What would you like to build today?
            </Typography>
          </Box>
        </motion.div>

        {/* Quick Actions Grid */}
        <Grid container spacing={3}>
          {actionCards.map((card, index) => (
            <Grid item xs={12} sm={6} lg={3} key={index}>
              <motion.div variants={fadeInUp}>
                <Card sx={{ 
                  height: '100%', 
                  transition: 'all 0.3s',
                  '&:hover': { transform: 'translateY(-6px)', boxShadow: '0 12px 20px -10px rgba(0,0,0,0.1)' } 
                }}>
                  <CardActionArea 
                    onClick={() => navigate(card.path)} 
                    sx={{ height: '100%', p: 2, display: 'flex', flexDirection: 'column', alignItems: 'flex-start' }}
                  >
                    <CardContent sx={{ p: 1, width: '100%' }}>
                      <Avatar sx={{ bgcolor: card.color, width: 64, height: 64, mb: 3 }}>
                        {card.icon}
                      </Avatar>
                      <Typography variant="h6" sx={{ fontWeight: 600, mb: 1 }}>
                        {card.title}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        {card.description}
                      </Typography>
                    </CardContent>
                  </CardActionArea>
                </Card>
              </motion.div>
            </Grid>
          ))}
        </Grid>

        {/* Placeholder for Recent Activity (mock) */}
        <motion.div variants={fadeInUp}>
          <Box sx={{ mt: 6 }}>
            <Typography variant="h5" sx={{ fontWeight: 600, mb: 3 }}>
              Recent Activity
            </Typography>
            <Card sx={{ bgcolor: 'background.paper' }}>
              <CardContent sx={{ p: 4, textAlign: 'center' }}>
                <Typography variant="body1" color="text.secondary">
                  You haven't generated any floor plans yet. 
                </Typography>
                <Typography variant="body2" color="primary.main" sx={{ mt: 1, cursor: 'pointer', fontWeight: 600 }} onClick={() => navigate('/dashboard/recommend')}>
                  Get started with your first recommendation &rarr;
                </Typography>
              </CardContent>
            </Card>
          </Box>
        </motion.div>

      </motion.div>
    </Box>
  );
};

export default Dashboard;
