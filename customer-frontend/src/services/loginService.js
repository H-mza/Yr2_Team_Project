const API_BASE_URL = 'http://localhost:8080';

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
      body: JSON.stringify({ email, password })
    });

    if (!response.ok) {
      if (response.status === 401) {
        throw new Error('Invalid email or password');
      }
      throw new Error('Login failed');
    }

    const data = await response.json();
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
    const response = await fetch(`${API_BASE_URL}/auth/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name, email, password, roles })
    });

    if (!response.ok) {
      const data = await response.json();
      throw new Error(data.message || 'Registration failed');
    }

    const data = await response.json();
    return data;
  } catch (error) {
    if (error.message.includes('already exists') || error.message === 'Registration failed') {
      throw error;
    }
    throw new Error('Unable to connect to server');
  }
}

