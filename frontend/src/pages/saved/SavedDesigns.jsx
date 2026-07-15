import React, { useState, useEffect, useCallback } from 'react';
import {
  Box, Typography, Grid, Card, CardContent, CardActions,
  Button, Chip, IconButton, Tooltip, LinearProgress,
  Snackbar, Alert, Dialog, DialogTitle, DialogContent,
  DialogActions, Skeleton, Divider, Stack
} from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import axiosInstance from '../../api/axiosInstance';
import DeleteIcon            from '@mui/icons-material/Delete';
import EditIcon              from '@mui/icons-material/Edit';
import VisibilityIcon        from '@mui/icons-material/Visibility';
import KeyboardBackspaceIcon from '@mui/icons-material/KeyboardBackspace';
import FavoriteIcon          from '@mui/icons-material/Favorite';
import ContentCopyIcon       from '@mui/icons-material/ContentCopy';
import FloorPlanViewer       from '../../components/floorplan/FloorPlanViewer';
import FloorPlanCanvas       from '../../components/floorplan/FloorPlanCanvas';

const fadeInUp = {
  hidden:  { opacity: 0, y: 20 },
  visible: { opacity: 1, y: 0, transition: { duration: 0.4, ease: 'easeOut' } },
};
const stagger = {
  hidden:  { opacity: 0 },
  visible: { opacity: 1, transition: { staggerChildren: 0.08 } },
};

// ── Metric bar ────────────────────────────────────────────────────────────────
const MetricBar = ({ label, value, color }) => (
  <Box sx={{ mb: 0.8 }}>
    <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 0.3 }}>
      <Typography variant="caption" color="text.secondary">{label}</Typography>
      <Typography variant="caption" fontWeight={600}>{value}%</Typography>
    </Box>
    <LinearProgress
      variant="determinate" value={Math.min(100, value || 0)}
      sx={{ height: 5, borderRadius: 3, bgcolor: '#e0e0e0',
            '& .MuiLinearProgress-bar': { bgcolor: color } }}
    />
  </Box>
);

// ── Single design card ────────────────────────────────────────────────────────
const DesignCard = ({ design, onEdit, onView, onDelete, onDuplicate }) => {
  const savedAt = design.savedAt
    ? new Date(design.savedAt).toLocaleDateString('en-IN', {
        day: '2-digit', month: 'short', year: 'numeric'
      })
    : '—';

  return (
    <motion.div variants={fadeInUp}>
      <Card elevation={2} sx={{
        borderRadius: 3, overflow: 'hidden',
        transition: 'all 0.25s',
        '&:hover': { transform: 'translateY(-4px)', boxShadow: '0 8px 24px rgba(0,0,0,0.12)' }
      }}>
        {/* Mini floor plan preview */}
        <Box sx={{ bgcolor: '#f5f5f0', p: 1, display: 'flex', justifyContent: 'center' }}>
          {design.rooms?.length > 0 ? (
            <FloorPlanCanvas
              rooms={design.rooms}
              width={280} height={180}
              facingDirection={design.requirement?.facingDirection || 'NORTH'}
            />
          ) : (
            <Box sx={{ width: 280, height: 180, display: 'flex', alignItems: 'center',
                       justifyContent: 'center', bgcolor: '#eceff1', borderRadius: 1 }}>
              <Typography variant="caption" color="text.secondary">No preview</Typography>
            </Box>
          )}
        </Box>

        <CardContent sx={{ pb: 1 }}>
          <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 1 }}>
            <Box sx={{ flex: 1, mr: 1 }}>
              <Typography variant="subtitle1" fontWeight={700}
                sx={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                {design.templateName || 'Untitled Design'}
              </Typography>
              <Typography variant="caption" color="text.secondary">{savedAt}</Typography>
            </Box>
            <Chip
              label={`${design.score || 0}%`} size="small"
              color={design.score > 80 ? 'success' : 'warning'}
              sx={{ fontWeight: 700, flexShrink: 0 }}
            />
          </Box>

          {(design.vastuScore || design.ventilationScore || design.spaceUtilization) && (
            <Box sx={{ mt: 1 }}>
              <MetricBar label="Vastu"       value={design.vastuScore       || 0} color="#7b1fa2" />
              <MetricBar label="Ventilation" value={design.ventilationScore || 0} color="#388e3c" />
              <MetricBar label="Space Use"   value={design.spaceUtilization || 0} color="#1976d2" />
            </Box>
          )}

          {design.tags?.length > 0 && (
            <Stack direction="row" flexWrap="wrap" gap={0.5} sx={{ mt: 1 }}>
              {design.tags.map((t, i) => (
                <Chip key={i} label={t} size="small" variant="outlined" />
              ))}
            </Stack>
          )}

          {design.notes && (
            <Typography variant="caption" color="text.secondary"
              sx={{ display: 'block', mt: 0.5, fontStyle: 'italic',
                    overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
              "{design.notes}"
            </Typography>
          )}
        </CardContent>

        <Divider />

        <CardActions sx={{ px: 2, py: 1, justifyContent: 'space-between' }}>
          <Box sx={{ display: 'flex', gap: 0.5 }}>
            <Tooltip title="View floor plan">
              <IconButton size="small" onClick={() => onView(design)}>
                <VisibilityIcon fontSize="small" />
              </IconButton>
            </Tooltip>
            <Tooltip title="Edit floor plan">
              <IconButton size="small" color="primary" onClick={() => onEdit(design)}>
                <EditIcon fontSize="small" />
              </IconButton>
            </Tooltip>
            <Tooltip title="Duplicate design">
              <IconButton size="small" color="secondary" onClick={() => onDuplicate(design)}>
                <ContentCopyIcon fontSize="small" />
              </IconButton>
            </Tooltip>
          </Box>
          <Tooltip title="Delete design">
            <IconButton size="small" color="error" onClick={() => onDelete(design)}>
              <DeleteIcon fontSize="small" />
            </IconButton>
          </Tooltip>
        </CardActions>
      </Card>
    </motion.div>
  );
};

// ── Main page ─────────────────────────────────────────────────────────────────
const SavedDesigns = () => {
  const navigate = useNavigate();

  const [designs,      setDesigns]      = useState([]);
  const [loading,      setLoading]      = useState(true);
  const [viewDesign,   setViewDesign]   = useState(null);
  const [editDesign,   setEditDesign]   = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting,     setDeleting]     = useState(false);
  const [snackbar,     setSnackbar]     = useState({ open: false, message: '', severity: 'success' });

  const fetchDesigns = useCallback(async () => {
    setLoading(true);
    try {
      const token = localStorage.getItem('token');
      const res   = await axiosInstance.get('/api/saved', {
        headers: { Authorization: `Bearer ${token}` }
      });
      setDesigns(res.data?.data || []);
    } catch {
      setSnackbar({ open: true, message: 'Failed to load saved designs.', severity: 'error' });
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { fetchDesigns(); }, [fetchDesigns]);

  const handleDuplicate = async (design) => {
    try {
      const token = localStorage.getItem('token');
      await axiosInstance.post(`/api/saved/${design.id}/duplicate`, {}, {
        headers: { Authorization: `Bearer ${token}` }
      });
      setSnackbar({ open: true, message: 'Design duplicated.', severity: 'success' });
      fetchDesigns();
    } catch {
      setSnackbar({ open: true, message: 'Failed to duplicate design.', severity: 'error' });
    }
  };

  const handleConfirmDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      const token = localStorage.getItem('token');
      await axiosInstance.delete(`/api/saved/${deleteTarget.id}`, {
        headers: { Authorization: `Bearer ${token}` }
      });
      setDesigns(prev => prev.filter(d => d.id !== deleteTarget.id));
      setSnackbar({ open: true, message: 'Design deleted.', severity: 'success' });
    } catch {
      setSnackbar({ open: true, message: 'Failed to delete design.', severity: 'error' });
    } finally {
      setDeleting(false);
      setDeleteTarget(null);
    }
  };

  return (
    <Box>
      <Button startIcon={<KeyboardBackspaceIcon />} onClick={() => navigate('/dashboard')} sx={{ mb: 3 }}>
        Back to Dashboard
      </Button>

      <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5, mb: 4 }}>
        <FavoriteIcon color="error" />
        <Typography variant="h4" fontWeight={700}>Saved Designs</Typography>
        {!loading && (
          <Chip label={`${designs.length} design${designs.length !== 1 ? 's' : ''}`} size="small" />
        )}
      </Box>

      {/* Loading skeletons */}
      {loading && (
        <Grid container spacing={3}>
          {[1, 2, 3].map(i => (
            <Grid item xs={12} sm={6} md={4} key={i}>
              <Skeleton variant="rectangular" height={380} sx={{ borderRadius: 3 }} />
            </Grid>
          ))}
        </Grid>
      )}

      {/* Empty state */}
      {!loading && designs.length === 0 && (
        <Box sx={{ textAlign: 'center', py: 10 }}>
          <FavoriteIcon sx={{ fontSize: 64, color: '#e0e0e0', mb: 2 }} />
          <Typography variant="h6" color="text.secondary">No saved designs yet.</Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
            Generate a floor plan and save it to see it here.
          </Typography>
          <Button variant="contained" onClick={() => navigate('/dashboard/recommend')}>
            Generate Floor Plan
          </Button>
        </Box>
      )}

      {/* Design grid */}
      {!loading && designs.length > 0 && (
        <motion.div initial="hidden" animate="visible" variants={stagger}>
          <Grid container spacing={3}>
            {designs.map(design => (
              <Grid item xs={12} sm={6} md={4} key={design.id}>
                <DesignCard
                  design={design}
                  onView={d => setViewDesign(d)}
                  onEdit={d => setEditDesign(d)}
                  onDelete={d => setDeleteTarget(d)}
                  onDuplicate={handleDuplicate}
                />
              </Grid>
            ))}
          </Grid>
        </motion.div>
      )}

      {/* View Dialog */}
      <Dialog open={!!viewDesign} onClose={() => setViewDesign(null)} maxWidth="md" fullWidth>
        <DialogTitle>
          {viewDesign?.templateName || 'Floor Plan'}
          <Typography component="span" variant="caption" color="text.secondary" sx={{ ml: 1 }}>
            (view only)
          </Typography>
        </DialogTitle>
        <DialogContent>
          {viewDesign?.rooms?.length > 0 && (
            <Box sx={{ overflowX: 'auto' }}>
              <FloorPlanCanvas
                rooms={viewDesign.rooms}
                width={720} height={540}
                facingDirection={viewDesign.requirement?.facingDirection || 'NORTH'}
              />
            </Box>
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => { setEditDesign(viewDesign); setViewDesign(null); }}
            startIcon={<EditIcon />}>
            Edit
          </Button>
          <Button onClick={() => setViewDesign(null)} variant="contained">Close</Button>
        </DialogActions>
      </Dialog>

      {/* Edit Dialog — full-width editor */}
      <Dialog
        open={!!editDesign}
        onClose={() => { setEditDesign(null); fetchDesigns(); }}
        maxWidth={false} fullWidth
        PaperProps={{ sx: { width: '98vw', maxWidth: '98vw', m: 1 } }}
      >
        <DialogTitle>Edit: {editDesign?.templateName || 'Floor Plan'}</DialogTitle>
        <DialogContent sx={{ p: 2, overflowX: 'auto' }}>
          {editDesign && (
            <FloorPlanViewer
              initialRooms={editDesign.rooms || []}
              savedDesignId={editDesign.id}
              requirement={editDesign.requirement}
              vastuScore={editDesign.vastuScore}
              ventilationScore={editDesign.ventilationScore}
              spaceUtilization={editDesign.spaceUtilization}
              facingDirection={editDesign.requirement?.facingDirection || 'NORTH'}
              defaultMode="edit2d"
              canvasWidth={800}
              canvasHeight={600}
            />
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => { setEditDesign(null); fetchDesigns(); }} variant="contained">
            Done
          </Button>
        </DialogActions>
      </Dialog>

      {/* Delete Confirm Dialog */}
      <Dialog open={!!deleteTarget} onClose={() => setDeleteTarget(null)} maxWidth="xs" fullWidth>
        <DialogTitle>Delete Design?</DialogTitle>
        <DialogContent>
          <Typography>
            Delete "{deleteTarget?.templateName}"? This cannot be undone.
          </Typography>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDeleteTarget(null)} disabled={deleting}>Cancel</Button>
          <Button onClick={handleConfirmDelete} color="error" variant="contained" disabled={deleting}>
            {deleting ? 'Deleting…' : 'Delete'}
          </Button>
        </DialogActions>
      </Dialog>

      <Snackbar open={snackbar.open} autoHideDuration={4000}
        onClose={() => setSnackbar(s => ({ ...s, open: false }))}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}>
        <Alert severity={snackbar.severity} sx={{ width: '100%' }}>{snackbar.message}</Alert>
      </Snackbar>
    </Box>
  );
};

export default SavedDesigns;
