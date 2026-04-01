const API_BASE_URL = import.meta.env.VITE_API_URL || (import.meta.env.DEV ? 'http://localhost:8080/api' : '/api');

/**
 * Retrieve auth token from local storage.
 *
 * @returns {string|null} JWT token if available.
 */
function getAuthToken() {
  return sessionStorage.getItem('token');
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
    case 'ordered':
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
    price: Number(orderItem.unitPrice || 0),
    quantity: Number(orderItem.quanity ?? orderItem.quantity ?? 0)
  }));

  return {
    id: order.id,
    table: order.tableNumber,
    creationTime: order.creationTime,
    completedTime: order.completedTime,
    status: normalizeStatus(order.status),
    paid: order.paidFor,
    items,
    customer: order.customer && {
      id: order.customer.id,
      name: order.customer.name,
      email: order.customer.email
    },
    waiter: order.waiter && {
      id: order.waiter.id,
      name: order.waiter.name,
      email: order.waiter.email
    },
    note: order.note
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
    body: JSON.stringify({
      itemId: itemId, 
      quantity: quantity 
    })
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
      description: item.description,
      imageUrl: item.imageUrl,
      price: Number(item.price),
      costToCreate: Number(item.costToCreate),
      calories: Number(item.calories),
      stock: Number(item.stock),
      menuCategory: {
        id: item.menuCategory.id,
        name: item.menuCategory.name
      },
      allergens: item.allergens?.map(a => ({
        id: a.id,
        name: a.name
      })),
      dietaryRestrictions: item.allergens?.map(d => ({
        id: d.id,
        name: d.name
      }))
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
 * Update menu item.
 *
 * @param {number} item Menu item.
 * @returns {Promise<void>} Resolves when update succeeds.
 */
export async function updateMenuItem(item) {
  const response = await fetch(`${API_BASE_URL}/menu-item/${item.id}`, {
    method: 'PUT',
    headers: getAuthHeaders(),
    body: JSON.stringify({ 
      id: item.id,
      name: item.name,
      description: item.description,
      price: item.price,
      costToCreate: item.costToCreate,
      calories: item.calories,
      stock: item.stock,
      imageUrl: item.imageUrl,
    })
  });

  if (!response.ok) {
    throw new Error('Failed to update menu item.');
  }
}

/**
 * Delete menu item.
 *
 * @param {number} itemId Menu item id.
 * @returns {Promise<void>} Resolves when update succeeds.
 */
export async function deleteMenuItem(itemId) {
  const response = await fetch(`${API_BASE_URL}/menu-item/${itemId}`, {
    method: 'DELETE',
    headers: getAuthHeaders(),
  });
  if (!response.ok) {
    throw new Error('Failed to delete menu item.');
  }
}

/**
 * Create new menu item.
 *
 * @param {} item New menu item.
 * @returns {Promise<void>} Resolves when update succeeds.
 */
export async function addNewMenuItem(item) {
  const response = await fetch(`${API_BASE_URL}/menu-item`, {
    method: 'POST',
    headers: getAuthHeaders(),
    body: JSON.stringify({ 
      name: item.name,
      description: item.description,
      price: item.price,
      costToCreate: item.costToCreate,
      calories: item.calories,
      stock: item.stock,
      menuCategory: item.menuCategory,
      allergens: item.allergens,
      dietaryRestrictions: item.dietaryRestrictions
    })
  });
  if (!response.ok) {
    throw new Error('Failed to delete menu item.');
  }
  if (item.imageFile) {
    const data = await response.json();
    updateMenuItemImage(data.id, item.imageFile);
  }
}

/**
 * Update menu item image.
 *
 * @param {number} itemId Menu item id.
 * @param {File} file Image file.
 * @returns {Promise<void>} Resolves when update succeeds.
 */
export async function updateMenuItemImage(itemId, file) {
  const formData = new FormData();
  formData.append('image', file);

  const response = await fetch(`${API_BASE_URL}/menu-item/${itemId}/image`, {
    method: 'POST',
    headers: {
        Authorization: `Bearer ${getAuthToken()}`
    },
    body: formData
  });

  if (!response.ok) {
    throw new Error('Failed to update menu item image.');
  }
}

/**
 * Update menu item category.
 *
 * @param {number} itemId Menu item id.
 * @param {number} categoryId MenuCategory id.
 * @returns {Promise<void>} Resolves when update succeeds.
 */
export async function updateMenuItemCategory(itemId, categoryId) {
  const response = await fetch(`${API_BASE_URL}/menu-item/${itemId}/menu-category/${categoryId}`, {
    method: 'POST',
    headers: getAuthHeaders()
  });
  if (!response.ok) {
    throw new Error('Failed to update menu category.');
  }
}

/**
 * Add allergen to menu item.
 *
 * @param {number} itemId Menu item id.
 * @param {number} categoryId Allergen id.
 * @returns {Promise<void>} Resolves when update succeeds.
 */
export async function addMenuItemAllergen(itemId, allergenId) {
  const response = await fetch(`${API_BASE_URL}/menu-item/${itemId}/allergen/${allergenId}`, {
    method: 'POST',
    headers: getAuthHeaders()
  });
  if (!response.ok) {
    throw new Error('Failed to add allergen.');
  }
}

/**
 * Remove allergen from menu item.
 *
 * @param {number} itemId Menu item id.
 * @param {number} categoryId Allergen id.
 * @returns {Promise<void>} Resolves when update succeeds.
 */
export async function removeMenuItemAllergen(itemId, allergenId) {
  const response = await fetch(`${API_BASE_URL}/menu-item/${itemId}/allergen/${allergenId}`, {
    method: 'DELETE',
    headers: getAuthHeaders()
  });
  if (!response.ok) {
    throw new Error('Failed to add allergen.');
  }
}

/**
 * Add dietary restriction to menu item.
 *
 * @param {number} itemId Menu item id.
 * @param {number} categoryId Dietary restriction id.
 * @returns {Promise<void>} Resolves when update succeeds.
 */
export async function addMenuItemDietaryRestriction(itemId, dietaryRestrictionId) {
  const response = await fetch(`${API_BASE_URL}/menu-item/${itemId}/dietary-restriction/${dietaryRestrictionId}`, {
    method: 'POST',
    headers: getAuthHeaders()
  });
  if (!response.ok) {
    throw new Error('Failed to add dietary restriction.');
  }
}

/**
 * Remove dietary restriction from menu item.
 *
 * @param {number} itemId Menu item id.
 * @param {number} categoryId Dietary restriction id.
 * @returns {Promise<void>} Resolves when update succeeds.
 */
export async function removeMenuItemDietaryRestriction(itemId, dietaryRestrictionId) {
  const response = await fetch(`${API_BASE_URL}/menu-item/${itemId}/dietary-restriction/${dietaryRestrictionId}`, {
    method: 'DELETE',
    headers: getAuthHeaders()
  });
  if (!response.ok) {
    throw new Error('Failed to add dietary restriction.');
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

/**
 * Assign logged in waiter to order.
 * 
 * @param {number} orderId The order ID.
 * @returns {Promise<void>} Resolves when waiter is assigned.
 */
export async function assignWaiter(orderId) {
    const response = await fetch(`${API_BASE_URL}/order/${orderId}/waiter`, {
    method: 'PATCH',
    headers: getAuthHeaders()
  });

  if (!response.ok) {
    throw new Error('Failed to assign waiter.');
  }
}

/**
 * Update note of o rder.
 * 
 * @param {number} orderId The order ID.
 * @param {string} note The note.
 * @returns {Promise<void>} Resolves when note is updated.
 */
export async function updateNote(orderId, note) {
    const response = await fetch(`${API_BASE_URL}/order/${orderId}/note`, {
    method: 'PATCH',
    headers: getAuthHeaders(),
    body: JSON.stringify({ note: note })
  });

  if (!response.ok) {
    throw new Error('Failed to update note.');
  }
}