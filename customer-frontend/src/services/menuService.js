const API_BASE_URL = 'http://localhost:8080';

/**
 * Fetch all menu categories from the backend
 * @returns {Promise<Array>} Array of menu categories
 */
export async function getAllCategories() {
  try {
    const response = await fetch(`${API_BASE_URL}/menu-category`);
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`);
    }
    const data = await response.json();
    return data;
  } catch (error) {
    console.error('Error fetching menu categories:', error);
    throw error;
  }
}

/**
 * Fetch all menu items from the backend
 * @returns {Promise<Array>} Array of menu items
 */
export async function getAllMenuItems() {
  try {
    const response = await fetch(`${API_BASE_URL}/menu-item`);
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`);
    }
    const data = await response.json();
    return data;
  } catch (error) {
    console.error('Error fetching menu items:', error);
    throw error;
  }
}
