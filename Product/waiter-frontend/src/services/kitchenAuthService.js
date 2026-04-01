const API_BASE_URL = import.meta.env.VITE_API_URL || (import.meta.env.DEV ? 'http://localhost:8080/api' : '/api');

/**
 * Convert HTTP status to a readable login error.
 *
 * @param {number} status - Response status code.
 * @returns {string} Error message for UI.
 */
function mapLoginError(status) {
  if (status === 400) {
    return 'Please check your input and try again.';
  }
  if (status === 401) {
    return 'Invalid email or password.';
  }
  if (status === 403) {
    return 'Access denied.';
  }
  return 'Login failed.';
}

/**
 * Authenticate kitchen user against backend auth endpoint.
 *
 * @param {string} email - User email/username.
 * @param {string} password - User password.
 * @returns {Promise<Object>} Login payload including token and user info.
 * @throws {Error} If authentication fails or user has no kitchen access.
 */
export async function loginKitchen(email, password) {
  if (!email?.trim() || !password) {
    throw new Error('Please enter your email and password.');
  }

  let response;
  try {
    response = await fetch(`${API_BASE_URL}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: email.trim(), password })
    });
  } catch (error) {
    throw new Error('Unable to connect to server.');
  }

  if (!response.ok) {
    throw new Error(mapLoginError(response.status));
  }

  const raw = await response.text();
  if (!raw) {
    throw new Error('Login failed. Please try again.');
  }

  let data;
  try {
    data = JSON.parse(raw);
  } catch (error) {
    throw new Error('Unexpected login response from server.');
  }

  const roles = data?.userInfoDto?.roles || [];
  if (!roles.includes('ROLE_KITCHEN') && !roles.includes('ROLE_ADMIN')) {
    throw new Error('This account does not have kitchen access.');
  }

  if (!data?.token) {
    throw new Error('Login failed. Please try again.');
  }

  return data;
}
