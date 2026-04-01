const API_BASE_URL = import.meta.env.VITE_API_URL || (import.meta.env.DEV ? 'http://localhost:8080/api' : '/api');

/**
 * Login user with email and password
 * @param {string} email - User email
 * @param {string} password - User password
 * @returns {Promise<Object>} Response with token and email
 * @throws {Error} If login fails
 */
export async function loginUser(email, password) {
  try {
    const response = await fetch(`${API_BASE_URL}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: email, password })
    });

    if (!response.ok) {
      if (response.status === 401) {
        throw new Error('Invalid email or password');
      }
      throw new Error('Login failed');
    }

    const raw = await response.text();
    if (!raw) {
      throw new Error('Login failed');
    }

    const data = JSON.parse(raw);
    return data;
  } catch (error) {
    if (error.message === 'Invalid email or password' || error.message === 'Login failed') {
      throw error;
    }
    throw new Error('Unable to connect to server');
  }
}

/**
 * Register new user
 * @param {string} name - User full name
 * @param {string} email - User email
 * @param {string} password - User password
 * @param {string} roles - User role (default: 'ROLE_USER')
 * @returns {Promise<Object>} Response with registration status
 * @throws {Error} If registration fails
 */
export async function registerUser(name, email, password, roles = 'ROLE_USER') {
  try {
    const response = await fetch(`${API_BASE_URL}/auth/register/customer`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name, email, password, roles })
    });

    if (!response.ok) {
      const errorText = await response.text();
      let message = 'Registration failed';

      if (errorText) {
        try {
          const errorData = JSON.parse(errorText);
          message = errorData.message || errorData.error || message;
        } catch (parseError) {
          message = errorText;
        }
      }

      throw new Error(message);
    }

    const raw = await response.text();
    if (!raw) {
      return { success: true };
    }

    try {
      return JSON.parse(raw);
    } catch (parseError) {
      return { success: true };
    }
  } catch (error) {
    if (error.message.includes('already exists') || error.message === 'Registration failed') {
      throw error;
    }

    if (error.message && error.message !== 'Failed to fetch') {
      throw error;
    }

    throw new Error('Unable to connect to server');
  }
}

/**
 * Handle login form submission
 * @param {Event} e - Form event
 * @param {string} email - User email
 * @param {string} password - User password
 * @param {Function} setError - Function to set error message
 * @param {Function} navigate - React Router navigate function
 */
export async function handleLogin(e, email, password, setError, navigate) {
  if (e != null) {
    e.preventDefault();
  }
  setError('');

  try {
    const data = await loginUser(email, password);
    const roles = data?.userInfoDto?.roles || [];

    if (!roles.includes('ROLE_CUSTOMER')) {
      throw new Error('This account does not have customer access');
    }

    sessionStorage.setItem('token', data.token);
    sessionStorage.setItem('userId', String(data.userInfoDto?.id ?? ''));
    sessionStorage.setItem('userEmail', data.userInfoDto?.email || email);
    sessionStorage.setItem('userRoles', JSON.stringify(roles));
    sessionStorage.setItem('userName', data.userInfoDto?.name || 'Customer');
    navigate('/menu');
  } catch (err) {
    setError(err.message);
  }
}

/**
 * Handle register form submission
 * @param {Event} e - Form event
 * @param {string} name - User name
 * @param {string} email - User email
 * @param {string} password - User password
 * @param {string} confirmPassword - Confirmation password
 * @param {Function} setError - Function to set error message
 * @param {Function} setIsRegistering - Function to toggle registration mode
 * @param {Function} setPassword - Function to clear password
 * @param {Function} setConfirmPassword - Function to clear confirm password
 * @param {Function} setName - Function to clear name
 */
export async function handleRegister(e, name, email, password, confirmPassword, setError, setIsRegistering, setPassword, setConfirmPassword, setName) {
  if (e != null) {
    e.preventDefault();
  }
  setError('');

  if (password !== confirmPassword) {
    setError('Passwords do not match');
    return;
  }

  try {
    await registerUser(name, email, password, 'ROLE_USER');
    setIsRegistering(false);
    setPassword('');
    setConfirmPassword('');
    setName('');
    setError('');
    return true;
  } catch (err) {
    setError(err.message);
  }
}

/**
 * Check if user is authenticated
 * @returns {boolean} True if user has valid token
 */
export function isAuthenticated() {
  const token = sessionStorage.getItem('token');
  return token !== null && token !== undefined && token !== '';
}

/**
 * Verify token with backend
 * @returns {Promise<boolean>} True if token is valid
 */
export async function verifyToken() {
  const token = getAuthToken();
  
  if (!token) {
    return false;
  }

  try {
    // Try to access a protected endpoint to verify token
    const response = await fetch(`${API_BASE_URL}/auth/verify`, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    });

    if (response.ok) {
      return true;
    }
    
    // Token is invalid or expired - clear it
    logout();
    return false;
  } catch (error) {
    // If backend cannot verify token, do not allow authenticated actions.
    return false;
  }
}

/**
 * Get authentication token
 * @returns {string|null} Token if exists, null otherwise
 */
export function getAuthToken() {
  return sessionStorage.getItem('token');
}

/**
 * Check if current authenticated session has customer role.
 * @returns {boolean} True if roles include ROLE_CUSTOMER
 */
export function hasCustomerAccess() {
  try {
    const roles = JSON.parse(sessionStorage.getItem('userRoles') || '[]');
    return Array.isArray(roles) && roles.includes('ROLE_CUSTOMER');
  } catch (error) {
    return false;
  }
}

/**
 * Logout user by removing token and user data
 */
export function logout() {
  sessionStorage.removeItem('token');
  sessionStorage.removeItem('userId');
  sessionStorage.removeItem('userEmail');
  sessionStorage.removeItem('userRoles');
  sessionStorage.removeItem('userName');
}
