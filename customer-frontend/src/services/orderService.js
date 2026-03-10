const API_BASE_URL = 'http://localhost:8080';

/**
 * Create a new order
 * @param {number} tableNumber - Table number for the order
 * @param {string} token - JWT auth token
 * @returns {Promise<Object>} Created order
 */
export async function createOrder(tableNumber, token) {
  const response = await fetch(`${API_BASE_URL}/order`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({ tableNumber })
  });

  if (!response.ok) {
    throw new Error('Failed to create order');
  }

  return await response.json();
}

/**
 * Add or update an item in an order
 * @param {number} orderId - ID of the order
 * @param {number} itemId - ID of the menu item
 * @param {number} quantity - Quantity of the item
 * @param {string} token - JWT auth token
 * @returns {Promise<Object>} Updated order
 */
export async function setOrderItem(orderId, itemId, quantity, token) {
  const response = await fetch(`${API_BASE_URL}/order/${orderId}/item`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({ itemId, quantity })
  });

  if (!response.ok) {
    throw new Error('Failed to update order item');
  }

  return await response.json();
}

/**
 * Get all orders
 * @param {string} token - JWT auth token
 * @returns {Promise<Array>} List of orders
 */
export async function getAllOrders(token) {
  const response = await fetch(`${API_BASE_URL}/order`, {
    method: 'GET',
    headers: {
      'Authorization': `Bearer ${token}`
    }
  });

  if (!response.ok) {
    throw new Error('Failed to fetch orders');
  }

  return await response.json();
}

/**
 * Update order status
 * @param {number} orderId - ID of the order
 * @param {string} status - New status (ORDERED, PREPARING, READY, DELIVERED, CANCELLED, COMPLETE)
 * @param {string} token - JWT auth token
 * @returns {Promise<Object>} Updated order
 */
export async function updateOrderStatus(orderId, status, token) {
  const response = await fetch(`${API_BASE_URL}/order/${orderId}/status`, {
    method: 'PATCH',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({ status })
  });

  if (!response.ok) {
    throw new Error('Failed to update order status');
  }

  return await response.json();
}
