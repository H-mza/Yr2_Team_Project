const API_BASE_URL = import.meta.env.VITE_API_URL || (import.meta.env.DEV ? 'http://localhost:8080/api' : '/api');
import { getAuthToken } from './loginService'

/**
 * Create a new alert.
 *
 * @param {number} tableNumber Table number associated with alert.
 * @param {string} description Alert description.
 * @returns {Promise<void>} Resolves when alert is created.
 */
export async function createAlert(tableNumber, description) {
  const response = await fetch(`${API_BASE_URL}/alerts`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${getAuthToken()}`,
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ tableNumber, description })
  });

  if (!response.ok) {
    throw new Error('Failed to create alert.');
  }
}

/**
 * Start an alert prompt.
 * 
 * @returns {void}
 */
export async function promptAlert(setError) {
  const tableInput = window.prompt('Enter table number for the alert:');
  if (!tableInput) {
      setError && setError('Please enter a valid table number');
      return;
  }
  const tableNumber = Number(tableInput);
  if (!Number.isInteger(tableNumber) || tableNumber < 1) {
      setError && setError('Please enter a valid table number.');
      return;
  }
  const description = window.prompt('Enter alert message:', 'Waiter assistance requested');
  if (!description || !description.trim()) {
      setError && setError('Alert description is required.');
      return;
  }
  try {
      await createAlert(tableNumber, description.trim());
  } catch (err) {
      setError && setError(err.message || 'Failed to send alert.');
  }
}