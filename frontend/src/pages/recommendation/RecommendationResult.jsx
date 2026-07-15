import React, { useState } from 'react';
import {
  Box, Typography, Grid, Card, CardContent,
  Chip, Button, Divider, List, ListItem, ListItemIcon, ListItemText,
  Snackbar, Alert, Dialog, DialogTitle, DialogContent, DialogActions,
  TextField, LinearProgress, Tooltip
} from '@mui/material';
import { useLocation, useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import axiosInstance from '../../api/axiosInstance';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import BuildIcon from '@mui/icons-material/Build';
import LightbulbIcon from '@mui/icons-material/Lightbulb';
import AutoAwesomeIcon from '@mui/icons-material/AutoAwesome';
import BookmarkAddIcon from '@mui/icons-material/BookmarkAdd';
import KeyboardBackspaceIcon from '@mui/icons-material/KeyboardBackspace';
import EditIcon from '@mui/icons-material/Edit';
import FloorPlanViewer from '../../components/floorplan/FloorPlanViewer';

const staggerContainer = {
  hidden: { opacity: 0 },
  visible: { opacity: 1, transition: { staggerChildren: 0.1 } }
};

const fadeInUp = {
  hidden: { opacity: 0, y: 20 },
  visible: { opacity: 1, y: 0, transition: { duration: 0.5, ease: 'easeOut' } }
};

const MetricBar = ({ label, value, color }) => (
  <Box sx={{ mb: 1 }}>
    <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 0.5 }}>
      <Typography variant="caption" color="text.secondary">{label}</Typography>
      <Typography variant="caption" fontWeight={600}>{value}%</Typography>
    </Box>
    <LinearProgress variant="determinate" value={value} sx={{ height: 6, borderRadius: 3, bgcolor: '#e0e0e0', '& .MuiLinearProgress-bar': { bgcolor: color } }} />
  </Box>
);

const RecommendationResult = () => {
  const location = useLocation();
  const navigate = useNavigate();

  const recommendations = location.state?.recommendations || [];
  const requirement      = location.state?.requirement || null;

  const [saving, setSaving] = useState(false);
  const [snackbar, setSnackbar] = useState({ open: false, message: '', severity: 'success' });
  const [saveDialogOpen, setSaveDialogOpen] = useState(false);
  const [currentRecId, setCurrentRecId] = useState(null);
  const [saveNotes, setSaveNotes] = useState('');
  const [savedDesignIds, setSavedDesignIds] = useState({});
  // (edit mode now handled inside FloorPlanViewer)

  if (!recommendations || recommendations.length === 0) {
    return (
      <Box sx={{ textAlign: 'center', py: 10 }}>
        <Typography variant="h5" color="text.secondary">No recommendations found.</Typography>
        <Button variant="contained" sx={{ mt: 3 }} onClick={() => navigate('/dashboard/recommend')}>
          Go Back
        </Button>
      </Box>
    );
  }

  const bestMatch = recommendations[0];
  const alternatives = recommendations.slice(1);

  const handleSaveClick = (recId) => {
    setCurrentRecId(recId);
    setSaveNotes('');
    setSaveDialogOpen(true);
  };

  const handleConfirmSave = async () => {
    setSaving(true);
    try {
      const token = localStorage.getItem('token');
      const res = await axiosInstance.post('/api/saved', {
        recommendationId: currentRecId,
        notes: saveNotes,
        tags: ['favorite']
      }, { headers: { Authorization: `Bearer ${token}` } });

      // Store the saved design ID so the editor can call PUT /layout
      if (res.data?.data?.id) {
        setSavedDesignIds(prev => ({ ...prev, [currentRecId]: res.data.data.id }));
      }

      setSnackbar({ open: true, message: 'Design saved! You can now edit the layout.', severity: 'success' });
      setSaveDialogOpen(false);
    } catch (err) {
      if (err.response?.status !== 401) {
        setSnackbar({
          open: true,
          message: err.response?.data?.message || 'Failed to save design.',
          severity: 'error'
        });
      }
    } finally {
      setSaving(false);
    }
  };

  const renderRecommendationCard = (rec, isBest = false) => {
    const savedDesignId = savedDesignIds[rec.id] || null;

    return (
      <Card
        elevation={isBest ? 4 : 1}
        sx={{
          mb: 4,
          border: isBest ? '2px solid' : 'none',
          borderColor: 'primary.main',
          borderRadius: 3,
          overflow: 'hidden'
        }}
      >
        <Grid container>
          {/* Floor Plan Panel */}
          <Grid item xs={12} md={5}>
            <Box sx={{ p: 2, bgcolor: '#f8f9fa', height: '100%', minHeight: 300 }}>
              <Typography variant="subtitle2" fontWeight={600} sx={{ mb: 1 }}>Floor Plan</Typography>

              {/* Space Metrics */}
              {(rec.vastuScore || rec.ventilationScore || rec.spaceUtilization) && (
                <Box sx={{ mb: 2 }}>
                  <MetricBar label="Vastu Score"       value={rec.vastuScore       || 0} color="#7b1fa2" />
                  <MetricBar label="Ventilation"       value={rec.ventilationScore || 0} color="#388e3c" />
                  <MetricBar label="Space Utilization" value={rec.spaceUtilization || 0} color="#1976d2" />
                </Box>
              )}

              {/* Unified 2D/3D viewer */}
              {rec.rooms && rec.rooms.length > 0 ? (
                <FloorPlanViewer
                  initialRooms={rec.rooms}
                  savedDesignId={savedDesignId}
                  recommendationId={rec.id}
                  requirement={requirement}
                  vastuScore={rec.vastuScore}
                  ventilationScore={rec.ventilationScore}
                  spaceUtilization={rec.spaceUtilization}
                  facingDirection={requirement?.facingDirection || 'NORTH'}
                  canvasWidth={500}
                  canvasHeight={380}
                />
              ) : (
                <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center',
                           height: 200, bgcolor: '#f0f0f0', borderRadius: 2 }}>
                  <Typography variant="body2" color="text.secondary">Floor plan generating…</Typography>
                </Box>
              )}
            </Box>
          </Grid>

          {/* Details Panel */}
          <Grid item xs={12} md={7}>
            <CardContent sx={{ p: 4 }}>
              <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 2 }}>
                <Box>
                  {isBest && (
                    <Chip label="Best Match" color="primary" icon={<AutoAwesomeIcon />} sx={{ mb: 1, fontWeight: 'bold' }} />
                  )}
                  <Typography variant="h4" sx={{ fontWeight: 700, mb: 1 }}>{rec.templateName}</Typography>
                  <Typography variant="subtitle1" color="text.secondary">{rec.layoutSummary}</Typography>
                </Box>
                <Chip
                  label={`${rec.score}% Match`}
                  color={rec.score > 80 ? 'success' : 'warning'}
                  sx={{ fontWeight: 'bold', ml: 1, flexShrink: 0 }}
                />
              </Box>

              <Divider sx={{ my: 3 }} />

              <Grid container spacing={3}>
                <Grid item xs={12} sm={6}>
                  <Typography variant="subtitle2" color="primary" sx={{ mb: 1, display: 'flex', alignItems: 'center', gap: 1 }}>
                    <LightbulbIcon fontSize="small" /> AI Space Tips
                  </Typography>
                  <List dense>
                    {rec.spaceUtilizationTips?.slice(0, 3).map((tip, idx) => (
                      <ListItem key={idx} disablePadding sx={{ mb: 1, alignItems: 'flex-start' }}>
                        <ListItemIcon sx={{ minWidth: 28, mt: 0.5 }}>
                          <CheckCircleIcon fontSize="small" color="success" />
                        </ListItemIcon>
                        <ListItemText primary={tip} primaryTypographyProps={{ variant: 'body2' }} />
                      </ListItem>
                    ))}
                  </List>
                </Grid>
                <Grid item xs={12} sm={6}>
                  <Typography variant="subtitle2" color="secondary" sx={{ mb: 1, display: 'flex', alignItems: 'center', gap: 1 }}>
                    <BuildIcon fontSize="small" /> Construction Advice
                  </Typography>
                  <List dense>
                    {rec.constructionAdvice?.slice(0, 3).map((advice, idx) => (
                      <ListItem key={idx} disablePadding sx={{ mb: 1, alignItems: 'flex-start' }}>
                        <ListItemIcon sx={{ minWidth: 28, mt: 0.5 }}>
                          <CheckCircleIcon fontSize="small" color="secondary" />
                        </ListItemIcon>
                        <ListItemText primary={advice} primaryTypographyProps={{ variant: 'body2' }} />
                      </ListItem>
                    ))}
                  </List>
                </Grid>
              </Grid>

              <Divider sx={{ my: 3 }} />

              <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 2 }}>
                <Box>
                  <Typography variant="body2" color="text.secondary">Estimated Cost</Typography>
                  <Typography variant="h5" sx={{ fontWeight: 700 }}>
                    ₹{rec.estimatedCostMin}L – ₹{rec.estimatedCostMax}L
                  </Typography>
                </Box>
                <Button
                  variant={isBest ? 'contained' : 'outlined'}
                  color="primary"
                  size="large"
                  startIcon={<BookmarkAddIcon />}
                  onClick={() => handleSaveClick(rec.id)}
                  disabled={!!savedDesignIds[rec.id]}
                >
                  {savedDesignIds[rec.id] ? 'Saved ✓' : 'Save Design'}
                </Button>
              </Box>
            </CardContent>
          </Grid>
        </Grid>
      </Card>
    );
  };

  return (
    <Box sx={{ maxWidth: 1100, mx: 'auto', py: 2 }}>
      <Button startIcon={<KeyboardBackspaceIcon />} onClick={() => navigate('/dashboard/recommend')} sx={{ mb: 3 }}>
        Back to Requirements
      </Button>

      <motion.div initial="hidden" animate="visible" variants={staggerContainer}>
        <motion.div variants={fadeInUp}>
          <Typography variant="h3" sx={{ fontWeight: 700, mb: 1 }}>Your AI Recommendations</Typography>
          <Typography variant="subtitle1" color="text.secondary" sx={{ mb: 5 }}>
            We've analyzed your plot area, budget, and family needs. Here are the best matches.
          </Typography>
        </motion.div>

        <motion.div variants={fadeInUp}>
          <Typography variant="h5" sx={{ fontWeight: 600, mb: 2 }}>Top Recommendation</Typography>
          {renderRecommendationCard(bestMatch, true)}
        </motion.div>

        {alternatives.length > 0 && (
          <motion.div variants={fadeInUp}>
            <Typography variant="h5" sx={{ fontWeight: 600, mb: 2, mt: 6 }}>Alternative Options</Typography>
            {alternatives.map((alt, index) => (
              <Box key={index} sx={{ mb: 4 }}>{renderRecommendationCard(alt, false)}</Box>
            ))}
          </motion.div>
        )}
      </motion.div>

      {/* Save Dialog */}
      <Dialog open={saveDialogOpen} onClose={() => setSaveDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Save Design</DialogTitle>
        <DialogContent>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            Add optional notes. After saving, you can edit and export the floor plan.
          </Typography>
          <TextField
            autoFocus
            margin="dense"
            label="Personal Notes (Optional)"
            fullWidth
            multiline
            rows={3}
            variant="outlined"
            value={saveNotes}
            onChange={(e) => setSaveNotes(e.target.value)}
          />
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2 }}>
          <Button onClick={() => setSaveDialogOpen(false)} disabled={saving}>Cancel</Button>
          <Button onClick={handleConfirmSave} variant="contained" disabled={saving}>
            {saving ? 'Saving…' : 'Confirm Save'}
          </Button>
        </DialogActions>
      </Dialog>

      <Snackbar
        open={snackbar.open}
        autoHideDuration={6000}
        onClose={() => setSnackbar(s => ({ ...s, open: false }))}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}
      >
        <Alert severity={snackbar.severity} sx={{ width: '100%' }}>{snackbar.message}</Alert>
      </Snackbar>
    </Box>
  );
};

export default RecommendationResult;
