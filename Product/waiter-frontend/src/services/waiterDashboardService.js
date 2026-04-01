const API_BASE_URL =
  import.meta.env.VITE_API_URL || (import.meta.env.DEV ? 'http://localhost:8080' : '');

/**
 * Retrieve auth token from local storage.
 *
 * @returns {string|null} JWT token if available.
 */
function getAuthToken() {
  return localStorage.getItem('token');
}

/**
 * Build headers for authenticated requests.
 *
 * @returns {Object} Headers with Authorization token.
 */
function getAuthHeaders() {
  const token = getAuthToken();
  if (!token) {
    throw new Error('Please log in again.');
  }

  return {
    'Content-Type': 'application/json',
    Authorization: `Bearer ${token}`
  };
}

/**
 * Normalize backend order status for UI usage.
 *
 * @param {string} status Backend order status enum.
 * @returns {string} UI status value.
 */
function normalizeStatus(status) {
  switch (status) {
    case 'ORDERED':
      return 'new';
    case 'PREPARING':
      return 'preparing';
    case 'READY':
      return 'ready';
    case 'DELIVERED':
      return 'delivered';
    case 'CANCELLED':
      return 'cancelled';
    case 'COMPLETE':
      return 'complete';
    default:
      return 'new';
  }
}

/**
 * Convert UI status to backend enum.
 *
 * @param {string} status UI status value.
 * @returns {string} Backend order status enum.
 */
function toBackendStatus(status) {
  switch (status) {
    case 'new':
      return 'ORDERED';
    case 'preparing':
      return 'PREPARING';
    case 'ready':
      return 'READY';
    case 'delivered':
      return 'DELIVERED';
    case 'cancelled':
      return 'CANCELLED';
    case 'complete':
      return 'COMPLETE';
    default:
      return 'ORDERED';
  }
}

/**
 * Format order DTO to dashboard view model.
 *
 * @param {Object} order Backend order DTO.
 * @returns {Object} UI-ready order object.
 */
function mapOrder(order) {
  const items = (order.items || []).map((orderItem) => ({
    id: orderItem.menuItem?.id,
    name: orderItem.menuItem?.name || 'Item',
    price: Number(orderItem.menuItem?.price || 0),
    quantity: Number(orderItem.quanity ?? orderItem.quantity ?? 0)
  }));

  return {
    id: order.id,
    table: order.tableNumber,
    timeOrdered: order.creationTime,
    time: new Date(order.creationTime).toLocaleTimeString('en-GB', {
      hour: '2-digit',
      minute: '2-digit'
    }),
    status: normalizeStatus(order.status),
    items
  };
}

/**
 * Fetch all orders and map for waiter dashboard.
 *
 * @returns {Promise<Object[]>} List of mapped orders.
 */
export async function getDashboardOrders() {
  const response = await fetch(`${API_BASE_URL}/order`, {
    method: 'GET',
    headers: getAuthHeaders(),
    cache: 'no-store'
  });

  if (!response.ok) {
    throw new Error('Failed to load orders.');
  }

  const data = await response.json();
  return data.map(mapOrder);
}

/**
 * Update order status.
 *
 * @param {number} orderId Order id.
 * @param {string} status UI status value.
 * @returns {Promise<void>} Resolves when update succeeds.
 */
export async function updateOrderStatus(orderId, status) {
  const response = await fetch(`${API_BASE_URL}/order/${orderId}/status`, {
    method: 'PATCH',
    headers: getAuthHeaders(),
    body: JSON.stringify({ status: toBackendStatus(status) })
  });

  if (!response.ok) {
    throw new Error('Failed to update order status.');
  }
}

/**
 * Update quantity for a specific order item.
 *
 * @param {number} orderId Order id.
 * @param {number} itemId Menu item id.
 * @param {number} quantity Quantity value.
 * @returns {Promise<void>} Resolves when update succeeds.
 */
export async function updateOrderItem(orderId, itemId, quantity) {
  const response = await fetch(`${API_BASE_URL}/order/${orderId}/item`, {
    method: 'POST',
    headers: getAuthHeaders(),
    body: JSON.stringify({ itemId, quantity })
  });

  if (!response.ok) {
    throw new Error('Failed to update order items.');
  }
}

/**
 * Fetch menu items and group them by menu category.
 *
 * @returns {Promise<Object[]>} Grouped menu availability data.
 */
export async function getMenuAvailability() {
  const response = await fetch(`${API_BASE_URL}/menu-item`, {
    method: 'GET',
    headers: getAuthHeaders(),
    cache: 'no-store'
  });

  if (!response.ok) {
    throw new Error('Failed to load menu availability.');
  }

  const data = await response.json();
  const grouped = data.reduce((acc, item) => {
    const category = item.menuCategory?.name || 'OTHER';
    if (!acc[category]) {
      acc[category] = [];
    }

    acc[category].push({
      id: item.id,
      name: item.name,
      stock: Number(item.stock || 0),
      status: Number(item.stock || 0) > 0 ? 'available' : 'unavailable'
    });

    return acc;
  }, {});

  return Object.entries(grouped).map(([category, items]) => ({
    category,
    items
  }));
}

/**
 * Update menu item stock based on availability status.
 *
 * @param {number} itemId Menu item id.
 * @param {string} status Availability status.
 * @returns {Promise<void>} Resolves when update succeeds.
 */
export async function updateMenuItemAvailability(itemId, status) {
  const stock = status === 'available' ? 5 : 0;

  const response = await fetch(`${API_BASE_URL}/menu-item/${itemId}/stock`, {
    method: 'PATCH',
    headers: getAuthHeaders(),
    body: JSON.stringify({ stock })
  });

  if (!response.ok) {
    throw new Error('Failed to update menu item availability.');
  }
}

/**
 * Fetch open customer alerts.
 *
 * @returns {Promise<Object[]>} Open alerts from backend.
 */
export async function getOpenAlerts() {
  const response = await fetch(`${API_BASE_URL}/alerts/open`, {
    method: 'GET',
    headers: getAuthHeaders(),
    cache: 'no-store'
  });

  if (!response.ok) {
    throw new Error('Failed to load alerts.');
  }

  return response.json();
}

/**
 * Mark alert as resolved.
 *
 * @param {number} alertId Alert id.
 * @returns {Promise<void>} Resolves when update succeeds.
 */
export async function resolveAlert(alertId) {
  const response = await fetch(`${API_BASE_URL}/alerts/${alertId}/resolve`, {
    method: 'PUT',
    headers: getAuthHeaders()
  });

  if (!response.ok) {
    throw new Error('Failed to resolve alert.');
  }
}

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
    headers: getAuthHeaders(),
    body: JSON.stringify({ tableNumber, description })
  });

  if (!response.ok) {
    throw new Error('Failed to create alert.');
  }
}
