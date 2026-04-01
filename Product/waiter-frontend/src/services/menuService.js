const API_BASE_URL = import.meta.env.VITE_API_URL || (import.meta.env.DEV ? 'http://localhost:8080/api' : '/api');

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
    return data.sort((a, b) => Number(a.displayOrder) - Number(b.displayOrder));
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
    return data.sort((a, b) => a.name.localeCompare(b.name));
  } catch (error) {
    console.error('Error fetching menu items:', error);
    throw error;
  }
}

/**
 * Fetch all allergens from the backend
 * @returns {Promise<Array>} Array of allergens
 */
export async function getAllAllergens() {
  try {
    const response = await fetch(`${API_BASE_URL}/allergen`);
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`);
    }
    const data = await response.json();
    return data.sort((a, b) => a.name.localeCompare(b.name));
  } catch (error) {
    console.error('Error fetching allergens:', error);
    throw error;
  }
}

/**
 * Fetch all dietary restrictions from the backend
 * @returns {Promise<Array>} Array of dietary restrictions
 */
export async function getAllDietaryRestrictions() {
  try {
    const response = await fetch(`${API_BASE_URL}/dietary-restriction`);
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`);
    }
    const data = await response.json();
    return data.sort((a, b) => a.name.localeCompare(b.name));
  } catch (error) {
    console.error('Error fetching dietary restrictions:', error);
    throw error;
  }
}
