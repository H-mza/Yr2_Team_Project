const API_BASE_URL = import.meta.env.VITE_API_URL || (import.meta.env.DEV ? 'http://localhost:8080/api' : '/api');

/**
 * Map response status codes to user-facing messages.
 *
 * @param {number} status - HTTP response status code.
 * @param {string} [fallback='Request failed'] - Default error message.
 * @returns {string} Readable message for UI display.
 */
function getErrorMessage(status, fallback = 'Request failed') {
  if (status === 400) {
    return 'Please check the entered details.';
  }
  if (status === 401) {
    return 'Invalid email or password.';
  }
  if (status === 403) {
    return 'Access denied.';
  }
  return fallback;
}

/**
 * Authenticate a waiter user via backend login endpoint.
 *
 * @param {string} email - Waiter email.
 * @param {string} password - Waiter password.
 * @returns {Promise<Object>} Login response containing token and user info.
 * @throws {Error} If request fails, credentials are invalid, or role is not waiter/admin.
 */
export async function loginWaiter(email, password) {
  let response;

  try {
    response = await fetch(`${API_BASE_URL}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: email, password })
    });
  } catch (error) {
    throw new Error('Unable to connect to server.');
  }

  if (!response.ok) {
    throw new Error(getErrorMessage(response.status, 'Login failed.'));
  }

  const data = await response.json();
  const roles = data?.userInfoDto?.roles || [];

  if (!roles.includes('ROLE_WAITER') && !roles.includes('ROLE_ADMIN')) {
    throw new Error('This account does not have waiter access.');
  }

  return data;
}
