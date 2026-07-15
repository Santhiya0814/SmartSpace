import axios from 'axios';

/**
 * Global Axios instance for SmartSpace AI.
 *
 * Response interceptor behaviour:
 *   - HTTP 401  → clear session data, fire 'session-expired' event, redirect to /login after 2 s
 *   - All other responses pass through unchanged
 *
 * Using a custom DOM event instead of React state keeps this module free of
 * React dependencies, so it can be used safely in both component and non-
 * component contexts without circular imports.
 */
const axiosInstance = axios.create();

// Prevent multiple simultaneous 401 handlers from stacking
let isHandlingExpiry = false;

axiosInstance.interceptors.response.use(
  // ✅ Success — pass through unchanged
  (response) => response,

  // ❌ Error handler
  (error) => {
    const status = error?.response?.status;

    // Spring Security returns:
    //   401 – missing / no token
    //   403 – malformed / expired / invalid signature token
    // Both mean the session is invalid → treat identically.
    const isAuthError = status === 401 || status === 403;

    if (isAuthError && !isHandlingExpiry) {
      isHandlingExpiry = true;

      // 1. Clear all session data from localStorage
      localStorage.removeItem('token');
      localStorage.removeItem('user');

      // 2. Notify any mounted React component (SessionExpiredBanner) via DOM event
      window.dispatchEvent(new CustomEvent('session-expired'));

      // 3. Redirect to /login after 2 seconds
      setTimeout(() => {
        isHandlingExpiry = false;
        // Use window.location to work outside React Router context
        window.location.href = '/login';
      }, 2000);
    }

    return Promise.reject(error);
  }
);

export default axiosInstance;
