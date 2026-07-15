import React, { useState, useEffect } from 'react';
import { Snackbar, Alert, Typography } from '@mui/material';
import LockOutlinedIcon from '@mui/icons-material/LockOutlined';
import { Box } from '@mui/material';

/**
 * SessionExpiredBanner
 *
 * Listens for the custom DOM event 'session-expired' dispatched by axiosInstance.js.
 * When triggered it shows a dismissible MUI Snackbar informing the user that their
 * session has expired and that they will be redirected to the Login page in 2 seconds.
 *
 * Mount this component once near the root of the app (inside <App />).
 * No props required.
 */
const SessionExpiredBanner = () => {
  const [open, setOpen] = useState(false);

  useEffect(() => {
    const handleSessionExpired = () => {
      setOpen(true);
    };

    window.addEventListener('session-expired', handleSessionExpired);

    return () => {
      window.removeEventListener('session-expired', handleSessionExpired);
    };
  }, []);

  // Auto-close after 2.5 s (banner disappears just before/as redirect fires)
  const handleClose = (_, reason) => {
    if (reason === 'clickaway') return;
    setOpen(false);
  };

  return (
    <Snackbar
      open={open}
      autoHideDuration={2500}
      onClose={handleClose}
      anchorOrigin={{ vertical: 'top', horizontal: 'center' }}
    >
      <Alert
        onClose={handleClose}
        severity="warning"
        variant="filled"
        icon={<LockOutlinedIcon fontSize="inherit" />}
        sx={{
          width: '100%',
          fontSize: '0.95rem',
          borderRadius: 2,
          boxShadow: '0 8px 32px rgba(0,0,0,0.18)',
        }}
      >
        <Box>
          <Typography variant="subtitle2" fontWeight={700}>
            Session Expired
          </Typography>
          <Typography variant="body2">
            Your session has expired. Please log in again. Redirecting…
          </Typography>
        </Box>
      </Alert>
    </Snackbar>
  );
};

export default SessionExpiredBanner;
