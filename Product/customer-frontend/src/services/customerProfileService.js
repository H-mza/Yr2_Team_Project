const API_BASE_URL = import.meta.env.VITE_API_URL || (import.meta.env.DEV ? 'http://localhost:8080/api' : '/api');

/**
 * Update the logged-in customer's display name.
 * @param {string|number} userId - Customer user id
 * @param {string} name - New display name
 * @param {string} token - JWT auth token
 * @returns {Promise<Object>} Updated user profile DTO
 */
export async function updateCustomerProfile(userId, name, token) {
  const response = await fetch(`${API_BASE_URL}/user/${userId}/profile`, {
    method: 'PATCH',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify({ name: name.trim() }),
  });

  if (response.status === 401 || response.status === 403) {
    throw new Error('Not authorized.');
  }

  if (!response.ok) {
    const text = await response.text().catch(() => '');
    throw new Error(text || 'Could not update profile.');
  }

  return await response.json();
}
