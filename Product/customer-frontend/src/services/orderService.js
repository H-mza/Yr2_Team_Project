const API_BASE_URL = import.meta.env.VITE_API_URL || (import.meta.env.DEV ? 'http://localhost:8080/api' : '/api');

/**
 * Create a new order
 * @param {number} tableNumber - Table number for the order
 * @param {string} customerNote - Customer note for order
 * @param {string} token - JWT auth token
 * @returns {Promise<Object>} Created order
 */
export async function createOrder(tableNumber, customerNote, token) {
  const response = await fetch(`${API_BASE_URL}/order`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({ 
      tableNumber: tableNumber,
      note: customerNote
    })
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
 * Fetch all orders available to the authenticated session.
 * @param {string} token - JWT auth token
 * @returns {Promise<Object[]>} List of order DTOs
 */
export async function getOrders(token, customerId) {
  const customerEndpoint = customerId ? `${API_BASE_URL}/api/customer/${customerId}/orders` : null;

  if (customerEndpoint) {
    const scopedResponse = await fetch(customerEndpoint, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      cache: 'no-store'
    });

    if (scopedResponse.ok) {
      return await scopedResponse.json();
    }

    // If scoped endpoint fails due stale/missing user id, fall back to generic endpoint.
    if (scopedResponse.status !== 403 && scopedResponse.status !== 404) {
      throw new Error('Failed to load orders');
    }
  }

  const response = await fetch(`${API_BASE_URL}/order`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    cache: 'no-store'
  });

  if (!response.ok) {
    throw new Error('Failed to load orders');
  }

  return await response.json();
}

/**
 * Process payment for an order
 * @param {number} orderId - ID of the order to pay for
 * @param {string} stripeToken - Stripe token from tokenization
 * @param {number} amount - Total amount in pounds (will be converted to pence)
 * @param {string} email - Customer email address
 * @param {string} token - JWT auth token
 * @returns {Promise<Object>} Payment result from backend
 */
export async function processPayment(orderId, stripeToken, amount, email, token) {
  const response = await fetch(`${API_BASE_URL}/charge`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({
      orderId: orderId,
      amount: Math.round(amount * 100), // Convert pounds to pence
      stripeToken: stripeToken,
    })
  });
  
  if (!response.ok) {
    const errorData = await response.json().catch(() => ({}));
    throw new Error(errorData.message || 'Payment processing failed');
  }

  const raw = await response.text();
  if (!raw) {
    return { success: true };
  }

  try {
    return JSON.parse(raw);
  } catch (error) {
    return { success: true, raw };
  }
}
