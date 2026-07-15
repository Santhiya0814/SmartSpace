import React from 'react';
import { Box, Container, Typography, Button, Grid, Card, CardContent } from '@mui/material';
import { motion } from 'framer-motion';
import { useNavigate } from 'react-router-dom';
import AutoAwesomeIcon from '@mui/icons-material/AutoAwesome';
import ArchitectureIcon from '@mui/icons-material/Architecture';
import SpeedIcon from '@mui/icons-material/Speed';

// Animation variants
const fadeInUp = {
  hidden: { opacity: 0, y: 40 },
  visible: { opacity: 1, y: 0, transition: { duration: 0.6, ease: 'easeOut' } }
};

const staggerContainer = {
  hidden: { opacity: 0 },
  visible: {
    opacity: 1,
    transition: { staggerChildren: 0.2 }
  }
};

const features = [
  {
    title: 'AI-Powered Recommendations',
    description: 'Our intelligent engine analyzes your plot dimensions and architectural preferences to suggest the perfect floor plans.',
    icon: <AutoAwesomeIcon sx={{ fontSize: 40, color: 'primary.main' }} />
  },
  {
    title: 'Professional Templates',
    description: 'Browse through our library of highly optimized, realistic blueprints designed for modern living standards.',
    icon: <ArchitectureIcon sx={{ fontSize: 40, color: 'secondary.main' }} />
  },
  {
    title: 'Instant Results',
    description: 'Get matched with your ideal home layout in seconds, saving you weeks of architectural planning.',
    icon: <SpeedIcon sx={{ fontSize: 40, color: 'info.main' }} />
  }
];

const Home = () => {
  const navigate = useNavigate();

  return (
    <Box sx={{ flexGrow: 1, bgcolor: 'background.default' }}>
      {/* Hero Section */}
      <Box sx={{ 
        pt: { xs: 10, md: 15 }, 
        pb: { xs: 10, md: 12 },
        background: 'radial-gradient(circle at top right, rgba(37, 99, 235, 0.05), transparent 40%), radial-gradient(circle at bottom left, rgba(16, 185, 129, 0.05), transparent 40%)'
      }}>
        <Container maxWidth="lg">
          <motion.div initial="hidden" animate="visible" variants={staggerContainer}>
            <Grid container spacing={6} alignItems="center">
              <Grid item xs={12} md={7}>
                <motion.div variants={fadeInUp}>
                  <Typography variant="h1" sx={{ mb: 2, color: 'text.primary' }}>
                    Design Your Dream Home with <Box component="span" sx={{ color: 'primary.main' }}>AI Precision</Box>
                  </Typography>
                </motion.div>
                
                <motion.div variants={fadeInUp}>
                  <Typography variant="h5" sx={{ mb: 4, color: 'text.secondary', fontWeight: 400 }}>
                    Enter your plot details and let our recommendation engine find the perfect architectural blueprint for your space.
                  </Typography>
                </motion.div>
                
                <motion.div variants={fadeInUp}>
                  <Box sx={{ display: 'flex', gap: 2, flexWrap: 'wrap' }}>
                    <Button 
                      variant="contained" 
                      color="primary" 
                      size="large"
                      onClick={() => navigate('/register')}
                      sx={{ px: 4, py: 1.5, fontSize: '1.1rem' }}
                    >
                      Get Started Free
                    </Button>
                    <Button 
                      variant="outlined" 
                      color="inherit" 
                      size="large"
                      onClick={() => {
                        document.getElementById('features').scrollIntoView({ behavior: 'smooth' });
                      }}
                      sx={{ px: 4, py: 1.5, fontSize: '1.1rem', borderColor: 'divider' }}
                    >
                      Learn More
                    </Button>
                  </Box>
                </motion.div>
              </Grid>
              
              <Grid item xs={12} md={5}>
                <motion.div variants={fadeInUp}>
                  <Box 
                    sx={{ 
                      position: 'relative',
                      height: '400px',
                      borderRadius: '24px',
                      overflow: 'hidden',
                      boxShadow: '0 25px 50px -12px rgba(0, 0, 0, 0.15)',
                      backgroundImage: 'url("https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80")',
                      backgroundSize: 'cover',
                      backgroundPosition: 'center',
                    }}
                  >
                    <Box sx={{ 
                      position: 'absolute', 
                      bottom: 0, left: 0, right: 0, 
                      p: 3, 
                      background: 'linear-gradient(to top, rgba(0,0,0,0.8), transparent)' 
                    }}>
                      <Typography variant="h6" sx={{ color: 'white' }}>Modern Minimalist Layout</Typography>
                      <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.8)' }}>Recommended for 1200 sq.ft</Typography>
                    </Box>
                  </Box>
                </motion.div>
              </Grid>
            </Grid>
          </motion.div>
        </Container>
      </Box>

      {/* Features Section */}
      <Box id="features" sx={{ py: 10, bgcolor: 'white' }}>
        <Container maxWidth="lg">
          <Box sx={{ textAlign: 'center', mb: 8 }}>
            <Typography variant="h2" sx={{ mb: 2 }}>Why Choose SmartSpace?</Typography>
            <Typography variant="h6" color="text.secondary" sx={{ fontWeight: 400, maxWidth: '600px', mx: 'auto' }}>
              We combine architectural expertise with advanced algorithms to deliver unparalleled floor plan recommendations.
            </Typography>
          </Box>

          <Grid container spacing={4}>
            {features.map((feature, index) => (
              <Grid item xs={12} md={4} key={index}>
                <motion.div 
                  initial={{ opacity: 0, y: 20 }}
                  whileInView={{ opacity: 1, y: 0 }}
                  viewport={{ once: true, margin: "-50px" }}
                  transition={{ duration: 0.5, delay: index * 0.1 }}
                >
                  <Card sx={{ height: '100%', display: 'flex', flexDirection: 'column', p: 2, transition: 'transform 0.3s', '&:hover': { transform: 'translateY(-8px)' } }}>
                    <CardContent>
                      <Box sx={{ mb: 2, p: 2, bgcolor: 'background.default', borderRadius: '12px', display: 'inline-flex' }}>
                        {feature.icon}
                      </Box>
                      <Typography variant="h5" sx={{ mb: 1.5 }}>
                        {feature.title}
                      </Typography>
                      <Typography variant="body1" color="text.secondary">
                        {feature.description}
                      </Typography>
                    </CardContent>
                  </Card>
                </motion.div>
              </Grid>
            ))}
          </Grid>
        </Container>
      </Box>
    </Box>
  );
};

export default Home;
