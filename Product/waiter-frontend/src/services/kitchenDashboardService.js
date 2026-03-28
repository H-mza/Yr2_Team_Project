const API_BASE_URL = import.meta.env.VITE_API_URL || (import.meta.env.DEV ? 'http://localhost:8080' : '');

/**
 * Retrieve auth headers for secured API requests.
 *
 * @returns {Object} Request headers with bearer token.
 * @throws {Error} If user is not authenticated.
 */
function getAuthHeaders() {
  const token = localStorage.getItem('token');
  if (!token) {
    throw new Error('Please log in again.');
  }

  return {
    'Content-Type': 'application/json',
    Authorization: `Bearer ${token}`
  };
}

/**
 * Map backend order status to kitchen board status labels.
 *
 * @param {string} status - Backend order status.
 * @returns {string} Kitchen UI status.
 */
function toKitchenStatus(status) {
  switch (status) {
    case 'ORDERED':
      return 'new';
    case 'PREPARING':
      return 'preparing';
    case 'READY':
      return 'ready';
    default:
      return 'other';
  }
}

/**
 * Map kitchen board status labels to backend enum.
 *
 * @param {string} status - Kitchen UI status.
 * @returns {string} Backend order status.
 */
function toBackendStatus(status) {
  switch (status) {
    case 'new':
      return 'ORDERED';
    case 'preparing':
      return 'PREPARING';
    case 'ready':
      return 'READY';
    default:
      return 'ORDERED';
  }
}

/**
 * Convert backend order payload to kitchen dashboard shape.
 *
 * @param {Object} order - Backend order dto.
 * @returns {Object} Kitchen order object.
 */
function mapOrder(order) {
  const items = (order.items || []).map((item) => {
    const quantity = Number(item.quanity ?? item.quantity ?? 0);
    const name = item.menuItem?.name || 'Item';
    return {
      name: quantity > 0 ? `${quantity} x ${name}` : name,
      note: ''
    };
  });

  const createdAt = order.creationTime ? new Date(order.creationTime) : new Date();

  return {
    id: order.id,
    table: order.tableNumber,
    time: createdAt.toLocaleTimeString([], { 
      hour: '2-digit',
      minute: '2-digit',
      day: '2-digit',
      month: '2-digit',
      year: 'numeric' }
    ),
    timeOrdered: createdAt.toISOString(),
    status: toKitchenStatus(order.status),
    items,
    notes: ''
  };
}

/**
 * Fetch all orders and return only kitchen-relevant statuses.
 *
 * @returns {Promise<Object[]>} Kitchen board order list.
 */
export async function getKitchenOrders() {
  const response = await fetch(`${API_BASE_URL}/order`, {
    method: 'GET',
    headers: getAuthHeaders(),
    cache: 'no-store'
  });

  if (!response.ok) {
    throw new Error('Failed to load kitchen orders.');
  }

  const data = await response.json();
  return data
    .map(mapOrder)
    .filter((order) => ['new', 'preparing', 'ready'].includes(order.status));
}

/**
 * Update an order status from kitchen dashboard.
 *
 * @param {number} orderId - Order id.
 * @param {string} status - Kitchen status value.
 * @returns {Promise<void>} Resolves when update is successful.
 */
export async function updateKitchenOrderStatus(orderId, status) {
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
 * Subscribe to backend order-ready server-sent events.
 *
 * @param {Function} onOrderReady - Callback invoked with parsed event payload.
 * @returns {EventSource} Active EventSource instance.
 */
export function subscribeToOrderReadyEvents(onOrderReady) {
  const token = localStorage.getItem('token');
  if (!token) {
    throw new Error('Please log in again.');
  }

  const streamUrl = `${API_BASE_URL}/notifications/subscribe?token=${encodeURIComponent(token)}`;
  const source = new EventSource(streamUrl);

  source.addEventListener('order-ready', (event) => {
    try {
      const payload = JSON.parse(event.data);
      onOrderReady(payload);
    } catch (error) {
      onOrderReady(null);
    }
  });

  return source;
}
