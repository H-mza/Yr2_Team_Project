export const dietaryEmojiMap = {
  'vegetarian': '🌱',
  'vegan': '🥬',
  'non-veg': '🍗',
};

export const sortCategoriesByDisplayOrder = (categories) => {
  return [...categories].sort((a, b) => a.displayOrder - b.displayOrder);
};

export const toggleSelectionById = (prevIds, targetId) => {
  if (prevIds.includes(targetId)) {
    return prevIds.filter((id) => id !== targetId);
  }
  return [...prevIds, targetId];
};

export const itemMatchesDietaryFilter = (item, selectedDietaryRestrictions) => {
  if (selectedDietaryRestrictions.length === 0) return true;
  if (!item.dietaryRestrictions || item.dietaryRestrictions.length === 0) return false;

  const itemDietaryIds = item.dietaryRestrictions.map((restriction) => restriction.id);
  return selectedDietaryRestrictions.every((selectedId) => itemDietaryIds.includes(selectedId));
};

export const itemMatchesAllergenFilter = (item, selectedAllergens) => {
  if (selectedAllergens.length === 0) return true;
  if (!item.allergens || item.allergens.length === 0) return true;

  const itemAllergenIds = item.allergens.map((allergen) => allergen.id);
  return !selectedAllergens.some((selectedId) => itemAllergenIds.includes(selectedId));
};

export const getDietaryEmoji = (dietaryRestrictions) => {
  if (!dietaryRestrictions || dietaryRestrictions.length === 0) {
    return null;
  }

  const restrictionNames = dietaryRestrictions.map((restriction) => restriction.name.toLowerCase());

  let emojiString = '';
  for (const name of restrictionNames) {
    if (dietaryEmojiMap[name]) {
      emojiString += dietaryEmojiMap[name];
    }
  }
  return emojiString;
};

export const formatAllergens = (allergens) => {
  if (!allergens || allergens.length === 0) {
    return '';
  }
  return 'contains: ' + allergens.map((allergen) => allergen.name.toLowerCase()).join(', ');
};

export const formatPrice = (price) => `£${Number(price / 100).toFixed(2)}`;

export const formatCalories = (calories) => `(${calories} kcal)`;

export const addItemToOrderList = (prevOrderItems, item) => {
  const existing = prevOrderItems.find((orderItem) => orderItem.id === item.id);
  if (existing) {
    return prevOrderItems.map((orderItem) =>
      orderItem.id === item.id
        ? { ...orderItem, quantity: orderItem.quantity + 1 }
        : orderItem
    );
  }

  return [
    ...prevOrderItems,
    {
      id: item.id,
      name: item.name,
      price: Number(item.price),
      calories: Number(item.calories) || 0,
      quantity: 1,
      note: '',
    },
  ];
};

export const updateOrderItemQuantity = (prevOrderItems, itemId, delta) => {
  return prevOrderItems.flatMap((orderItem) => {
    if (orderItem.id !== itemId) return orderItem;
    const nextQuantity = orderItem.quantity + delta;
    if (nextQuantity <= 0) return [];
    return { ...orderItem, quantity: nextQuantity };
  });
};

export const updateOrderItemNote = (prevOrderItems, itemId, nextNote) => {
  return prevOrderItems.map((item) => (
    item.id === itemId ? { ...item, note: nextNote.trim() } : item
  ));
};

export const buildOrderNoteFromItems = (items) => {
  const noteLines = items
    .filter((item) => item.note && item.note.trim())
    .map((item) => `${item.name}: ${item.note.trim()}`);
  return noteLines.join(' | ');
};

export const calculateOrderSummary = (orderItems) => {
  const orderItemCount = orderItems.reduce((sum, item) => sum + item.quantity, 0);
  const orderTotalPrice = orderItems.reduce((sum, item) => sum + item.price * item.quantity, 0);
  const orderTotalCalories = orderItems.reduce((sum, item) => sum + item.calories * item.quantity, 0);

  return {
    orderItemCount,
    orderTotalPrice,
    orderTotalCalories,
  };
};

export const getItemsByCategory = (
  menuItems,
  categoryId,
  selectedDietaryRestrictions,
  selectedAllergens,
  searchTerm
) => {
  return menuItems.filter((item) => {
    const matchesCategory = item.menuCategory && item.menuCategory.id === categoryId;
    const matchesDietary = itemMatchesDietaryFilter(item, selectedDietaryRestrictions);
    const matchesAllergen = itemMatchesAllergenFilter(item, selectedAllergens);
    const matchesSearch = item.name.toLowerCase().includes(searchTerm.toLowerCase());
    const inStock = item.stock > 0;
    return matchesCategory && matchesDietary && matchesAllergen && matchesSearch && inStock;
  });
};

export const scrollToCategorySection = (sectionRefs, categoryId) => {
  const ref = sectionRefs.current[categoryId];
  if (ref) {
    ref.scrollIntoView({ behavior: 'smooth' });
  }
};

export const toggleBoolean = (currentValue) => !currentValue;

export const verifyCustomerSession = async (verifyToken, hasCustomerAccess) => {
  const isValid = await verifyToken();
  return isValid && hasCustomerAccess();
};

export const buildClearedFilters = () => ({
  selectedDietaryRestrictions: [],
  selectedAllergens: [],
});

export const getPromptedItemNote = (orderItems, itemId, promptFn = window.prompt) => {
  const orderItem = orderItems.find((item) => item.id === itemId);
  if (!orderItem) {
    return null;
  }

  const nextNote = promptFn(`Add note for ${orderItem.name}:`, orderItem.note || '');
  if (nextNote === null) {
    return null;
  }

  return nextNote;
};

export const navigateToCustomerLogin = (logout, navigate) => {
  logout();
  navigate('/customer-login');
};

export const navigateToOrderSummary = (navigate, tableNumber) => {
  navigate('/order-summary', {
    state: { tableNumber: parseInt(tableNumber, 10) },
  });
};

export const triggerAssistancePrompt = (promptAlert, alertFn = window.alert) => {
  promptAlert((message) => {
    alertFn(message);
  });
};

export const submitMenuOrder = async ({
  getAuthToken,
  verifyToken,
  hasCustomerAccess,
  logout,
  navigate,
  tableNumber,
  orderItems,
  setOrderLoading,
  setOrderItems,
  setIsOrderOpen,
  createOrder,
  setOrderItem,
  alertFn = window.alert,
}) => {
  const token = getAuthToken();
  const isValid = await verifyToken();

  if (!token || !isValid || !hasCustomerAccess()) {
    navigateToCustomerLogin(logout, navigate);
    return;
  }

  try {
    setOrderLoading(true);
    const orderNote = buildOrderNoteFromItems(orderItems);
    console.log(orderItems);
    console.log(tableNumber);
    const order = await createOrder(parseInt(tableNumber, 10), orderNote, token);
    console.log(order);
    for (const item of orderItems) {
      await setOrderItem(order.id, item.id, item.quantity, token);
    }
    setOrderItems([]);
    setIsOrderOpen(false);
    navigateToOrderSummary(navigate, tableNumber);
  } catch (error) {
    console.error('Error placing order:', error);
    alertFn('Failed to place order. Please try again.');
  } finally {
    setOrderLoading(false);
  }
};
