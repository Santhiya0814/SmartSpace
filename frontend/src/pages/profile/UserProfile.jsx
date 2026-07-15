import React, { useState, useEffect, useCallback } from 'react';
import {
  Box, Typography, Grid, Card, CardContent, Button, TextField,
  Avatar, Chip, Divider, Snackbar, Alert, Skeleton, Stack,
  IconButton, Tooltip, Paper
} from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import axiosInstance from '../../api/axiosInstance';
import EditIcon              from '@mui/icons-material/Edit';
import SaveIcon              from '@mui/icons-material/Save';
import CancelIcon            from '@mui/icons-material/Cancel';
import KeyboardBackspaceIcon from '@mui/icons-material/KeyboardBackspace';
import PersonIcon            from '@mui/icons-material/Person';
import EmailIcon             from '@mui/icons-material/Email';
import PhoneIcon             from '@mui/icons-material/Phone';
import LocationOnIcon        from '@mui/icons-material/LocationOn';
import AutoAwesomeIcon       from '@mui/icons-material/AutoAwesome';
import FavoriteIcon          from '@mui/icons-material/Favorite';
import CalendarTodayIcon     from '@mui/icons-material/CalendarToday';

const fadeInUp = {
  hidden:  { opacity: 0, y: 20 },
  visible: { opacity: 1, y: 0, transition: { duration: 0.4, ease: 'easeOut' } },
};
const stagger = {
  hidden:  { opacity: 0 },
  visible: { opacity: 1, transition: { staggerChildren: 0.1 } },
};

// ── Stat card ─────────────────────────────────────────────────────────────────
const StatCard = ({ icon, label, value, color }) => (
  <Card elevation={1} sx={{ borderRadius: 3, textAlign: 'center', p: 2 }}>
    <Box sx={{ color, mb: 1 }}>{icon}</Box>
    <Typography variant="h4" fontWeight={700}>{value ?? '—'}</Typography>
    <Typography variant="caption" color="text.secondary">{label}</Typography>
  </Card>
);

// ── Info row ──────────────────────────────────────────────────────────────────
const InfoRow = ({ icon, label, value }) => (
  <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5, py: 1 }}>
    <Box sx={{ color: 'text.secondary', display: 'flex' }}>{icon}</Box>
    <Box>
      <Typography variant="caption" color="text.secondary" display="block">{label}</Typography>
      <Typography variant="body2" fontWeight={500}>{value || '—'}</Typography>
    </Box>
  </Box>
);

// ── Main UserProfile page ─────────────────────────────────────────────────────
const UserProfile = () => {
  const navigate = useNavigate();

  const [profile,  setProfile]  = useState(null);
  const [stats,    setStats]    = useState(null);
  const [activities, setActivities] = useState([]);
  const [loading,  setLoading]  = useState(true);
  const [editing,  setEditing]  = useState(false);
  const [saving,   setSaving]   = useState(false);
  const [snackbar, setSnackbar] = useState({ open: false, message: '', severity: 'success' });

  // Edit form state
  const [form, setForm] = useState({
    name: '', phone: '', city: '', state: '', pincode: ''
  });

  // ── Fetch profile + stats ───────────────────────────────────────────────
  const fetchAll = useCallback(async () => {
    setLoading(true);
    try {
      const token = localStorage.getItem('token');
      const headers = { Authorization: `Bearer ${token}` };
      const [profRes, statsRes, recsRes, savedRes] = await Promise.all([
        axiosInstance.get('/api/user/profile', { headers }),
        axiosInstance.get('/api/user/stats',   { headers }),
        axiosInstance.get('/api/recommendation/history', { headers }),
        axiosInstance.get('/api/saved', { headers }),
      ]);
      const p = profRes.data?.data;
      setProfile(p);
      setStats(statsRes.data?.data);
      
      const recommendations = recsRes.data?.data || [];
      const savedDesigns = savedRes.data?.data || [];
      
      const combined = [];
      recommendations.forEach(r => {
        combined.push({
          id: `rec-${r.id}`,
          type: 'recommendation',
          text: `Generated floor plan: ${r.templateName || 'Untitled'} (${r.score || 0}% match)`,
          date: r.createdAt,
        });
      });
      savedDesigns.forEach(s => {
        combined.push({
          id: `save-${s.id}`,
          type: 'save',
          text: `Saved design: ${s.templateName || 'Untitled'} (Vastu Score: ${s.vastuScore || 0}%)`,
          date: s.savedAt,
        });
      });
      combined.sort((a, b) => new Date(b.date) - new Date(a.date));
      setActivities(combined.slice(0, 5));

      setForm({
        name:    p?.name    || '',
        phone:   p?.phone   || '',
        city:    p?.city    || '',
        state:   p?.state   || '',
        pincode: p?.pincode || '',
      });
    } catch {
      setSnackbar({ open: true, message: 'Failed to load profile.', severity: 'error' });
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { fetchAll(); }, [fetchAll]);

  // ── Save profile ────────────────────────────────────────────────────────
  const handleSave = async () => {
    setSaving(true);
    try {
      const token = localStorage.getItem('token');
      const res = await axiosInstance.put('/api/user/profile', form, {
        headers: { Authorization: `Bearer ${token}` }
      });
      const updated = res.data?.data;
      setProfile(updated);
      // Sync localStorage user name
      const stored = JSON.parse(localStorage.getItem('user') || '{}');
      localStorage.setItem('user', JSON.stringify({ ...stored, name: updated.name }));
      setEditing(false);
      setSnackbar({ open: true, message: 'Profile updated successfully!', severity: 'success' });
    } catch {
      setSnackbar({ open: true, message: 'Failed to update profile.', severity: 'error' });
    } finally {
      setSaving(false);
    }
  };

  const handleCancel = () => {
    setForm({
      name:    profile?.name    || '',
      phone:   profile?.phone   || '',
      city:    profile?.city    || '',
      state:   profile?.state   || '',
      pincode: profile?.pincode || '',
    });
    setEditing(false);
  };

  const createdAt = profile?.createdAt
    ? new Date(profile.createdAt).toLocaleDateString('en-IN', {
        day: '2-digit', month: 'long', year: 'numeric'
      })
    : '—';

  // ── Avatar initials ─────────────────────────────────────────────────────
  const initials = profile?.name
    ? profile.name.split(' ').map(w => w[0]).join('').toUpperCase().slice(0, 2)
    : '?';

  // ── Loading skeleton ────────────────────────────────────────────────────
  if (loading) {
    return (
      <Box>
        <Skeleton variant="rectangular" height={200} sx={{ borderRadius: 3, mb: 3 }} />
        <Grid container spacing={3}>
          {[1, 2, 3].map(i => (
            <Grid item xs={12} sm={4} key={i}>
              <Skeleton variant="rectangular" height={120} sx={{ borderRadius: 3 }} />
            </Grid>
          ))}
        </Grid>
      </Box>
    );
  }

  // ── Render ──────────────────────────────────────────────────────────────
  return (
    <Box>
      <Button startIcon={<KeyboardBackspaceIcon />} onClick={() => navigate('/dashboard')} sx={{ mb: 3 }}>
        Back to Dashboard
      </Button>

      <motion.div initial="hidden" animate="visible" variants={stagger}>

        {/* ── Profile header card ── */}
        <motion.div variants={fadeInUp}>
          <Card elevation={2} sx={{ borderRadius: 3, mb: 3, overflow: 'visible' }}>
            <CardContent sx={{ p: 3 }}>
              <Box sx={{ display: 'flex', alignItems: 'flex-start', gap: 3, flexWrap: 'wrap' }}>
                {/* Avatar */}
                <Avatar
                  sx={{ width: 80, height: 80, bgcolor: 'primary.main',
                        fontSize: 28, fontWeight: 700, flexShrink: 0 }}
                  src={profile?.profileImage || undefined}
                >
                  {initials}
                </Avatar>

                {/* Name + role */}
                <Box sx={{ flex: 1 }}>
                  <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 0.5 }}>
                    <Typography variant="h4" fontWeight={700}>
                      {profile?.name || 'User'}
                    </Typography>
                    <Chip
                      label={profile?.role || 'USER'}
                      size="small"
                      color={profile?.role === 'ADMIN' ? 'error' : 'primary'}
                      sx={{ fontWeight: 700 }}
                    />
                  </Box>
                  <Typography variant="body1" color="text.secondary">{profile?.email}</Typography>
                  <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5, mt: 0.5 }}>
                    <CalendarTodayIcon sx={{ fontSize: 14, color: 'text.disabled' }} />
                    <Typography variant="caption" color="text.disabled">
                      Member since {createdAt}
                    </Typography>
                  </Box>
                </Box>

                {/* Edit button */}
                {!editing && (
                  <Tooltip title="Edit profile">
                    <IconButton onClick={() => setEditing(true)} color="primary">
                      <EditIcon />
                    </IconButton>
                  </Tooltip>
                )}
              </Box>
            </CardContent>
          </Card>
        </motion.div>

        {/* ── Stats row ── */}
        <motion.div variants={fadeInUp}>
          <Grid container spacing={2} sx={{ mb: 3 }}>
            <Grid item xs={12} sm={4}>
              <StatCard
                icon={<AutoAwesomeIcon sx={{ fontSize: 32 }} />}
                label="Floor Plans Generated"
                value={stats?.totalRecommendations ?? 0}
                color="#1976d2"
              />
            </Grid>
            <Grid item xs={12} sm={4}>
              <StatCard
                icon={<FavoriteIcon sx={{ fontSize: 32 }} />}
                label="Saved Designs"
                value={stats?.savedDesigns ?? 0}
                color="#e53935"
              />
            </Grid>
            <Grid item xs={12} sm={4}>
              <StatCard
                icon={<PersonIcon sx={{ fontSize: 32 }} />}
                label="Account Status"
                value="Active"
                color="#388e3c"
              />
            </Grid>
          </Grid>
        </motion.div>

        {/* ── Profile details / edit form ── */}
        <motion.div variants={fadeInUp}>
          <Grid container spacing={3}>

            {/* Info panel */}
            <Grid item xs={12} md={5}>
              <Paper elevation={1} sx={{ p: 3, borderRadius: 3 }}>
                <Typography variant="subtitle1" fontWeight={700} sx={{ mb: 2 }}>
                  Account Information
                </Typography>
                <InfoRow icon={<PersonIcon fontSize="small" />}    label="Full Name"  value={profile?.name} />
                <Divider sx={{ my: 0.5 }} />
                <InfoRow icon={<EmailIcon fontSize="small" />}     label="Email"      value={profile?.email} />
                <Divider sx={{ my: 0.5 }} />
                <InfoRow icon={<PhoneIcon fontSize="small" />}     label="Phone"      value={profile?.phone} />
                <Divider sx={{ my: 0.5 }} />
                <InfoRow
                  icon={<LocationOnIcon fontSize="small" />}
                  label="Location"
                  value={[profile?.city, profile?.state, profile?.pincode].filter(Boolean).join(', ')}
                />
              </Paper>
            </Grid>

            {/* Edit form */}
            <Grid item xs={12} md={7}>
              <Paper elevation={1} sx={{ p: 3, borderRadius: 3 }}>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
                  <Typography variant="subtitle1" fontWeight={700}>
                    {editing ? 'Edit Profile' : 'Profile Details'}
                  </Typography>
                  {!editing && (
                    <Button size="small" startIcon={<EditIcon />} onClick={() => setEditing(true)}>
                      Edit
                    </Button>
                  )}
                </Box>

                <Grid container spacing={2}>
                  <Grid item xs={12}>
                    <TextField
                      label="Full Name" fullWidth size="small"
                      value={form.name}
                      onChange={e => setForm(f => ({ ...f, name: e.target.value }))}
                      disabled={!editing}
                    />
                  </Grid>
                  <Grid item xs={12}>
                    <TextField
                      label="Email" fullWidth size="small"
                      value={profile?.email || ''}
                      disabled
                      helperText="Email cannot be changed"
                    />
                  </Grid>
                  <Grid item xs={12}>
                    <TextField
                      label="Phone Number" fullWidth size="small"
                      value={form.phone}
                      onChange={e => setForm(f => ({ ...f, phone: e.target.value }))}
                      disabled={!editing}
                    />
                  </Grid>
                  <Grid item xs={12} sm={5}>
                    <TextField
                      label="City" fullWidth size="small"
                      value={form.city}
                      onChange={e => setForm(f => ({ ...f, city: e.target.value }))}
                      disabled={!editing}
                    />
                  </Grid>
                  <Grid item xs={12} sm={4}>
                    <TextField
                      label="State" fullWidth size="small"
                      value={form.state}
                      onChange={e => setForm(f => ({ ...f, state: e.target.value }))}
                      disabled={!editing}
                    />
                  </Grid>
                  <Grid item xs={12} sm={3}>
                    <TextField
                      label="Pincode" fullWidth size="small"
                      value={form.pincode}
                      onChange={e => setForm(f => ({ ...f, pincode: e.target.value }))}
                      disabled={!editing}
                    />
                  </Grid>
                </Grid>

                {editing && (
                  <Stack direction="row" spacing={1} sx={{ mt: 2 }}>
                    <Button
                      variant="contained" startIcon={<SaveIcon />}
                      onClick={handleSave} disabled={saving}
                    >
                      {saving ? 'Saving…' : 'Save Changes'}
                    </Button>
                    <Button
                      variant="outlined" startIcon={<CancelIcon />}
                      onClick={handleCancel} disabled={saving}
                    >
                      Cancel
                    </Button>
                  </Stack>
                )}
              </Paper>
            </Grid>
          </Grid>
        </motion.div>

        {/* ── Activity History ── */}
        <motion.div variants={fadeInUp}>
          <Paper elevation={1} sx={{ p: 3, borderRadius: 3, mt: 3 }}>
            <Typography variant="subtitle1" fontWeight={700} sx={{ mb: 2 }}>
              Activity History
            </Typography>
            {activities.length === 0 ? (
              <Typography variant="body2" color="text.secondary">
                No recent activity. Generate a floor plan or save a design to see history here.
              </Typography>
            ) : (
              <Stack spacing={1.5}>
                {activities.map(act => (
                  <Box key={act.id} sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: 1 }}>
                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5 }}>
                      {act.type === 'recommendation' ? (
                        <AutoAwesomeIcon color="primary" sx={{ fontSize: 20 }} />
                      ) : (
                        <FavoriteIcon color="error" sx={{ fontSize: 20 }} />
                      )}
                      <Typography variant="body2" fontWeight={500}>
                        {act.text}
                      </Typography>
                    </Box>
                    <Typography variant="caption" color="text.secondary">
                      {new Date(act.date).toLocaleDateString('en-IN', {
                        day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit'
                      })}
                    </Typography>
                  </Box>
                ))}
              </Stack>
            )}
          </Paper>
        </motion.div>

        {/* ── Quick links ── */}
        <motion.div variants={fadeInUp}>
          <Paper elevation={1} sx={{ p: 3, borderRadius: 3, mt: 3 }}>
            <Typography variant="subtitle1" fontWeight={700} sx={{ mb: 2 }}>Quick Actions</Typography>
            <Stack direction="row" flexWrap="wrap" gap={1}>
              <Button variant="outlined" startIcon={<AutoAwesomeIcon />}
                onClick={() => navigate('/dashboard/recommend')}>
                Generate Floor Plan
              </Button>
              <Button variant="outlined" startIcon={<FavoriteIcon />}
                onClick={() => navigate('/dashboard/saved')}>
                View Saved Designs
              </Button>
            </Stack>
          </Paper>
        </motion.div>

      </motion.div>

      <Snackbar open={snackbar.open} autoHideDuration={4000}
        onClose={() => setSnackbar(s => ({ ...s, open: false }))}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}>
        <Alert severity={snackbar.severity} sx={{ width: '100%' }}>{snackbar.message}</Alert>
      </Snackbar>
    </Box>
  );
};

export default UserProfile;
