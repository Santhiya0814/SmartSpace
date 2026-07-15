import React, { useState } from 'react';
import { 
  Box, Typography, TextField, Button, Grid, Paper, 
  MenuItem, Select, InputLabel, FormControl, 
  FormControlLabel, Checkbox, InputAdornment, CircularProgress 
} from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import axiosInstance from '../../api/axiosInstance';

const fadeInUp = {
  hidden: { opacity: 0, y: 20 },
  visible: { opacity: 1, y: 0, transition: { duration: 0.5, ease: 'easeOut' } }
};

const RecommendationForm = () => {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const [formData, setFormData] = useState({
    plotArea: '',
    budget: '',
    bhkType: '2BHK',
    familySize: '',
    floors: '1',
    kitchenPreference: 'MODERN',
    facingDirection: 'NORTH',
    hasParking: true,
    hasGarden: false,
    hasBalcony: false,
    futureExpansion: false,
    specialRequirements: ''
  });

  // Since backend requires bathrooms, we'll auto-calculate or add a field. Adding a field is better.
  const [bathrooms, setBathrooms] = useState('2');

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value
    }));
  };

  const handleBathroomsChange = (e) => {
    setBathrooms(e.target.value);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError(null);

    // Basic validation
    if (formData.plotArea < 100) {
      setError("Plot area must be at least 100 sq ft.");
      setLoading(false);
      return;
    }
    if (formData.budget < 1) {
      setError("Budget must be at least 1 Lakh.");
      setLoading(false);
      return;
    }
    if (formData.familySize < 1) {
      setError("Family size must be at least 1.");
      setLoading(false);
      return;
    }

    try {
      const token = localStorage.getItem('token');
      
      const payload = {
        ...formData,
        plotArea: parseFloat(formData.plotArea),
        budget: parseFloat(formData.budget),
        familySize: parseInt(formData.familySize, 10),
        floors: parseInt(formData.floors, 10),
        bathrooms: parseInt(bathrooms, 10),
      };

      const response = await axiosInstance.post('/api/recommendation', payload, {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });

      if (response.data.success && response.data.data.length > 0) {
        navigate('/dashboard/recommend/result', { 
          state: { 
            recommendations: response.data.data,
            requirement: payload 
          } 
        });
      } else {
        setError("No recommendations found for these requirements. Try adjusting your constraints.");
      }
    } catch (err) {
      console.error('Recommendation API error:', err);
      // 401 errors are handled globally by axiosInstance interceptor (session-expired banner + redirect).
      // Only surface non-401 errors to the user inline.
      if (err.response?.status !== 401 && err.response?.status !== 403) {
        setError(
          err.response?.data?.message ||
          (err.response?.data?.errors && err.response.data.errors[0]?.defaultMessage) ||
          'An error occurred while generating recommendations.'
        );
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box sx={{ maxWidth: 900, mx: 'auto', py: 4 }}>
      <motion.div initial="hidden" animate="visible" variants={fadeInUp}>
        <Typography variant="h4" sx={{ fontWeight: 700, mb: 1, textAlign: 'center' }}>
          AI Floor Plan Recommendation
        </Typography>
        <Typography variant="subtitle1" color="text.secondary" sx={{ mb: 4, textAlign: 'center' }}>
          Tell us about your dream home and our AI engine will generate the best layouts.
        </Typography>

        <Paper elevation={3} sx={{ p: 4, borderRadius: 3 }}>
          {error && (
            <Box sx={{ mb: 3, p: 2, bgcolor: 'error.light', color: 'error.contrastText', borderRadius: 1 }}>
              <Typography variant="body2">{error}</Typography>
            </Box>
          )}

          <form onSubmit={handleSubmit}>
            <Grid container spacing={3}>
              <Grid item xs={12} sm={6}>
                <TextField
                  fullWidth
                  label="Plot Area"
                  name="plotArea"
                  type="number"
                  value={formData.plotArea}
                  onChange={handleChange}
                  required
                  InputProps={{
                    endAdornment: <InputAdornment position="end">sq.ft</InputAdornment>,
                  }}
                  helperText="Minimum 100 sq.ft"
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  fullWidth
                  label="Budget"
                  name="budget"
                  type="number"
                  value={formData.budget}
                  onChange={handleChange}
                  required
                  InputProps={{
                    endAdornment: <InputAdornment position="end">Lakhs (INR)</InputAdornment>,
                  }}
                  helperText="Minimum 1 Lakh"
                />
              </Grid>

              <Grid item xs={12} sm={4}>
                <FormControl fullWidth required>
                  <InputLabel>BHK Type</InputLabel>
                  <Select
                    name="bhkType"
                    value={formData.bhkType}
                    label="BHK Type"
                    onChange={handleChange}
                  >
                    <MenuItem value="1BHK">1 BHK</MenuItem>
                    <MenuItem value="2BHK">2 BHK</MenuItem>
                    <MenuItem value="3BHK">3 BHK</MenuItem>
                    <MenuItem value="4BHK">4 BHK</MenuItem>
                    <MenuItem value="5BHK+">5 BHK+</MenuItem>
                  </Select>
                </FormControl>
              </Grid>

              <Grid item xs={12} sm={4}>
                <TextField
                  fullWidth
                  label="Family Size"
                  name="familySize"
                  type="number"
                  value={formData.familySize}
                  onChange={handleChange}
                  required
                  InputProps={{ inputProps: { min: 1, max: 20 } }}
                />
              </Grid>

              <Grid item xs={12} sm={4}>
                <FormControl fullWidth required>
                  <InputLabel>Floors</InputLabel>
                  <Select
                    name="floors"
                    value={formData.floors}
                    label="Floors"
                    onChange={handleChange}
                  >
                    <MenuItem value="1">Single Floor</MenuItem>
                    <MenuItem value="2">G + 1 (Duplex)</MenuItem>
                    <MenuItem value="3">G + 2</MenuItem>
                    <MenuItem value="4">G + 3</MenuItem>
                  </Select>
                </FormControl>
              </Grid>

              <Grid item xs={12} sm={4}>
                <FormControl fullWidth required>
                  <InputLabel>Bathrooms</InputLabel>
                  <Select
                    value={bathrooms}
                    label="Bathrooms"
                    onChange={handleBathroomsChange}
                  >
                    <MenuItem value="1">1</MenuItem>
                    <MenuItem value="2">2</MenuItem>
                    <MenuItem value="3">3</MenuItem>
                    <MenuItem value="4">4+</MenuItem>
                  </Select>
                </FormControl>
              </Grid>

              <Grid item xs={12} sm={4}>
                <FormControl fullWidth required>
                  <InputLabel>Kitchen Style</InputLabel>
                  <Select
                    name="kitchenPreference"
                    value={formData.kitchenPreference}
                    label="Kitchen Style"
                    onChange={handleChange}
                  >
                    <MenuItem value="MODERN">Modern (Open)</MenuItem>
                    <MenuItem value="TRADITIONAL">Traditional (Closed)</MenuItem>
                    <MenuItem value="LUXURY">Luxury (Island)</MenuItem>
                  </Select>
                </FormControl>
              </Grid>

              <Grid item xs={12} sm={4}>
                <FormControl fullWidth>
                  <InputLabel>Facing Direction</InputLabel>
                  <Select
                    name="facingDirection"
                    value={formData.facingDirection}
                    label="Facing Direction"
                    onChange={handleChange}
                  >
                    <MenuItem value="NORTH">North Facing</MenuItem>
                    <MenuItem value="SOUTH">South Facing</MenuItem>
                    <MenuItem value="EAST">East Facing (Vastu)</MenuItem>
                    <MenuItem value="WEST">West Facing</MenuItem>
                  </Select>
                </FormControl>
              </Grid>

              <Grid item xs={12}>
                <Typography variant="subtitle2" sx={{ mb: 2, mt: 1, color: 'text.secondary' }}>
                  Features & Preferences
                </Typography>
                <Grid container spacing={2}>
                  <Grid item xs={6} sm={3}>
                    <FormControlLabel
                      control={<Checkbox checked={formData.hasParking} onChange={handleChange} name="hasParking" color="primary" />}
                      label="Car Parking"
                    />
                  </Grid>
                  <Grid item xs={6} sm={3}>
                    <FormControlLabel
                      control={<Checkbox checked={formData.hasGarden} onChange={handleChange} name="hasGarden" color="primary" />}
                      label="Garden Area"
                    />
                  </Grid>
                  <Grid item xs={6} sm={3}>
                    <FormControlLabel
                      control={<Checkbox checked={formData.hasBalcony} onChange={handleChange} name="hasBalcony" color="primary" />}
                      label="Balcony"
                    />
                  </Grid>
                  <Grid item xs={6} sm={3}>
                    <FormControlLabel
                      control={<Checkbox checked={formData.futureExpansion} onChange={handleChange} name="futureExpansion" color="primary" />}
                      label="Future Expansion"
                    />
                  </Grid>
                </Grid>
              </Grid>

              <Grid item xs={12}>
                <TextField
                  fullWidth
                  label="Vastu & Special Requirements (Optional)"
                  name="specialRequirements"
                  multiline
                  rows={3}
                  value={formData.specialRequirements}
                  onChange={handleChange}
                  placeholder="E.g. Need strict Vastu compliance for the kitchen, require a pooja room, etc."
                />
              </Grid>

              <Grid item xs={12} sx={{ mt: 2 }}>
                <Button
                  type="submit"
                  variant="contained"
                  color="primary"
                  size="large"
                  fullWidth
                  disabled={loading}
                  sx={{ py: 1.5, fontSize: '1.1rem', fontWeight: 600 }}
                >
                  {loading ? <CircularProgress size={26} color="inherit" /> : 'Generate AI Recommendations'}
                </Button>
              </Grid>
            </Grid>
          </form>
        </Paper>
      </motion.div>
    </Box>
  );
};

export default RecommendationForm;
