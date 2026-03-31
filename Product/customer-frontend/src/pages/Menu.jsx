import React, { useRef, useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import './Menu.css';
import { getAllMenuItems, getAllCategories, getAllDietaryRestrictions, getAllAllergens } from '../services/menuService';
import { isAuthenticated, verifyToken, getAuthToken, hasCustomerAccess, logout } from '../services/loginService';
import { createOrder, setOrderItem } from '../services/orderService';
import { promptAlert } from '../services/alertService';

// Menu page component displaying menu items with category navigation
function Menu() {
    const navigate = useNavigate();
    
    // State for menu items, categories, and UI
    const [menuItems, setMenuItems] = useState([]);
    const [categories, setCategories] = useState([]);
    const [dietary, setDietary] = useState([]);
    const [allergens, setAllergens] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [showFilterDropdown, setShowFilterDropdown] = useState(false);
    const [selectedDietaryRestrictions, setSelectedDietaryRestrictions] = useState([]);
    const [selectedAllergens, setSelectedAllergens] = useState([]);
    const [searchTerm, setSearchTerm] = useState('');
    const [orderItems, setOrderItems] = useState([]);
    const [isOrderOpen, setIsOrderOpen] = useState(false);
    const [tableNumber, setTableNumber] = useState('1');
    const [customerNote, setCustomerNote] = useState('');
    const [selectedImage, setSelectedImage] = useState(null);

    const [missingImageIds, setMissingImageIds] = useState(new Set());

    // Dynamic refs for each category section (keyed by category ID)
    const sectionRefs = useRef({});

    // Fetch menu items and categories on component mount
    useEffect(() => {
        const fetchData = async () => {
            try {
                setLoading(true);
                const [items, cats, dietaryList, allergenList] = await Promise.all([
                    getAllMenuItems(),
                    getAllCategories(),
                    getAllDietaryRestrictions(),
                    getAllAllergens()
                ]);
                setMenuItems(items);
                // Sort categories by displayOrder
                const sortedCats = [...cats].sort((a, b) => a.displayOrder - b.displayOrder);
                setCategories(sortedCats);
                setDietary(dietaryList);
                setAllergens(allergenList);
                setError(null);
            } catch (err) {
                setError('Failed to load menu items. Please try again later.');
                console.error('Error loading menu:', err);
            } finally {
                setLoading(false);
            }
        };

        fetchData();
    }, []);

    const scrollToSection = (categoryId) => {
        const ref = sectionRefs.current[categoryId];
        if (ref) {
            ref.scrollIntoView({ behavior: 'smooth' });
        }
    };

    // Toggle filter dropdown
    const toggleFilterDropdown = () => {
        setShowFilterDropdown(!showFilterDropdown);
    };

    // Handle dietary restriction checkbox toggle
    const handleDietaryToggle = (dietaryId) => {
        setSelectedDietaryRestrictions(prev => {
            if (prev.includes(dietaryId)) {
                return prev.filter(id => id !== dietaryId);
            } else {
                return [...prev, dietaryId];
            }
        });
    };

    // Handle allergen checkbox toggle
    const handleAllergenToggle = (allergenId) => {
        setSelectedAllergens(prev => {
            if (prev.includes(allergenId)) {
                return prev.filter(id => id !== allergenId);
            } else {
                return [...prev, allergenId];
            }
        });
    };

    // Clear all filters
    const clearAllFilters = () => {
        setSelectedDietaryRestrictions([]);
        setSelectedAllergens([]);
    };

    // Check if item matches selected dietary restrictions
    const itemMatchesDietaryFilter = (item) => {
        if (selectedDietaryRestrictions.length === 0) return true;
        if (!item.dietaryRestrictions || item.dietaryRestrictions.length === 0) return false;

        const itemDietaryIds = item.dietaryRestrictions.map(restriction => restriction.id);
        return selectedDietaryRestrictions.every(selectedId => itemDietaryIds.includes(selectedId));
    };

    // Check if item should be excluded based on allergen filters
    const itemMatchesAllergenFilter = (item) => {
        if (selectedAllergens.length === 0) return true;
        if (!item.allergens || item.allergens.length === 0) return true;

        const itemAllergenIds = item.allergens.map(allergen => allergen.id);
        return !selectedAllergens.some(selectedId => itemAllergenIds.includes(selectedId));
    };

    // Emoji mapping for dietary restrictions
    const dietaryEmojiMap = {
        'vegetarian': '🌱',
        'vegan': '🥬',
        'non-veg': '🍗',
    };

    // Helper function to get dietary emoji
    const getDietaryEmoji = (dietaryRestrictions) => {
        if (!dietaryRestrictions || dietaryRestrictions.length === 0) {
            return null;
        }

        const restrictionNames = dietaryRestrictions.map(r => r.name.toLowerCase());

        let emojiString = '';
        for (const name of restrictionNames) {
            if (dietaryEmojiMap[name]) {
                emojiString += dietaryEmojiMap[name];
            }
        }
        return emojiString;
    };

    // Helper function to format allergens
    const formatAllergens = (allergens) => {
        if (!allergens || allergens.length === 0) {
            return '';
        }
        return 'contains: ' + allergens.map(a => a.name.toLowerCase()).join(', ');
    };

    // Helper function to format price
    const formatPrice = (price) => {
        return `£${Number(price / 100).toFixed(2)}`;
    };

    // Helper function to format calories
    const formatCalories = (calories) => {
        return `(${calories} kcal)`;
    };

    const isLoggedIn = async () => {
        const isValid = await verifyToken();
        return isValid && hasCustomerAccess()
    }

    // Add item to order or increment quantity if already in order
    const addToOrder = async (item) => {
        // Check if user is authenticated by verifying token with backend
        if (!isLoggedIn()) {
            // Redirect to customer login page if token is invalid/expired
            logoutPage();
            return;
        }

        // User is authenticated - add item to order
        setOrderItems(prev => {
            const existing = prev.find(orderItem => orderItem.id === item.id);
            if (existing) {
                return prev.map(orderItem =>
                    orderItem.id === item.id
                        ? { ...orderItem, quantity: orderItem.quantity + 1 }
                        : orderItem
                );
            }
            return [
                ...prev,
                {
                    id: item.id,
                    name: item.name,
                    price: Number(item.price),
                    calories: Number(item.calories) || 0,
                    quantity: 1
                }
            ];
        });
    };

    // Update item quantity in order (removes item if quantity becomes 0)
    const updateQuantity = (itemId, delta) => {
        setOrderItems(prev => prev.flatMap(orderItem => {
            if (orderItem.id !== itemId) return orderItem;
            const nextQuantity = orderItem.quantity + delta;
            if (nextQuantity <= 0) return [];
            return { ...orderItem, quantity: nextQuantity };
        }));
    };

    // Clear all items from order and close the drawer
    const clearOrder = () => {
        setOrderItems([]);
        setCustomerNote('');
        setIsOrderOpen(false);
    };

    const logoutPage = () => {
        logout();
        navigate('/customer-login');
    }

    const navigateOrderSummary = () => {
        navigate('/order-summary', {
            state: { tableNumber: parseInt(tableNumber) }
        });
    }

    const topbarPromptAlert = () => {
        promptAlert((e) => {
            alert(e);
        });
    }

    // Place order by creating it on the backend and adding items
    const [orderLoading, setOrderLoading] = useState(false);
    const placeOrder = async () => {
        const token = getAuthToken();
        const isValid = await verifyToken();

        if (!token || !isValid || !hasCustomerAccess()) {
            logoutPage();
            return;
        }
        try {
            setOrderLoading(true);
            const order = await createOrder(parseInt(tableNumber), customerNote, token);
            for (const item of orderItems) {
                await setOrderItem(order.id, item.id, item.quantity, token);
            }
            setOrderItems([]);
            setIsOrderOpen(false);
            navigateOrderSummary();
        } catch (err) {
            console.error('Error placing order:', err);
            alert('Failed to place order. Please try again.');
        } finally {
            setOrderLoading(false);
        }
    };

    // Calculate order totals
    const orderItemCount = orderItems.reduce((sum, item) => sum + item.quantity, 0);
    const orderTotalPrice = orderItems.reduce((sum, item) => sum + item.price * item.quantity, 0);
    const orderTotalCalories = orderItems.reduce((sum, item) => sum + item.calories * item.quantity, 0);

    // Filter items by category ID, dietary restrictions, allergens, search term, and stock
    const getItemsByCategory = (categoryId) => {
        return menuItems.filter(item => {
            const matchesCategory = item.menuCategory && item.menuCategory.id === categoryId;
            const matchesDietary = itemMatchesDietaryFilter(item);
            const matchesAllergen = itemMatchesAllergenFilter(item);
            const matchesSearch = item.name.toLowerCase().includes(searchTerm.toLowerCase());
            const inStock = item.stock > 0;
            return matchesCategory && matchesDietary && matchesAllergen && matchesSearch && inStock;
        });
    };
    
    // Render a menu item
    const renderMenuItem = (item) => {
        const description = item.description ? item.description.trim() : '';

        const imageUrl = item.imageUrl;
        const isMissing = missingImageIds.has(item.id);

        return (
            <div key={item.id} className="menu-item">
                {imageUrl && !isMissing && (
                    <button className="menu-item-image-button" onClick={() => setSelectedImage(imageUrl)}>
                        <img
                            className="menu-item-image"
                            src={imageUrl}
                            alt={item.name}
                            onError={() => {
                                setMissingImageIds(prev => new Set(prev).add(item.id));
                                setExpandedItemId(null);
                            }}
                        />
                    </button>
                )}
                <div className="menu-item-content">
                    <div className="item-header">
                        <span className="item-name">
                            {item.name}
                            {getDietaryEmoji(item.dietaryRestrictions) && (
                                <span className="emoji">{getDietaryEmoji(item.dietaryRestrictions)}</span>
                            )}
                        </span>
                        <span className="item-price">{formatPrice(item.price)}</span>
                    </div>

                    {description && (
                        <div className="item-description">{description}</div>
                    )}

                    <div className="item-info-row">
                        <div className="item-allergens">{formatAllergens(item.allergens)}</div>
                        <div className="item-calories">{formatCalories(item.calories)}</div>
                    </div>

                    <div className="item-actions">
                        <button className="add-to-order-btn" onClick={() => addToOrder(item)}>
                            Add to Order
                        </button>
                    </div>
                </div>
            </div>
        );
    };

    // Loading state
    if (loading) {
        return (
            <div className="menu-container">
                <div className="menu-content">
                    <div className="menu-header">
                        <div className="menu-title">
                            <div className="the-text">THE</div>
                            <div className="menu-text">MENU</div>
                        </div>
                    </div>
                    <div style={{ textAlign: 'center', padding: '40px', fontSize: '1.2rem' }}>
                        Loading menu...
                    </div>
                </div>
            </div>
        );
    }

    // Error state
    if (error) {
        return (
            <div className="menu-container">
                <div className="menu-content">
                    <div className="menu-header">
                        <div className="menu-title">
                            <div className="the-text">THE</div>
                            <div className="menu-text">MENU</div>
                        </div>
                    </div>
                    <div style={{ textAlign: 'center', padding: '40px', fontSize: '1rem', color: '#ff6b6b' }}>
                        {error}
                    </div>
                </div>
            </div>
        );
    }

    // Empty state
    if (menuItems.length === 0) {
        return (
            <div className="menu-container">
                <div className="menu-content">
                    <div className="menu-header">
                        <div className="menu-title">
                            <div className="the-text">THE</div>
                            <div className="menu-text">MENU</div>
                        </div>
                    </div>
                    <div style={{ textAlign: 'center', padding: '40px', fontSize: '1rem' }}>
                        No menu items available
                    </div>
                </div>
            </div>
        );
    }
    
    return (
        <div className={`menu-container ${orderItemCount > 0 ? 'has-order-bar' : ''}`}>
            <div className="topbar">
                {
                    isAuthenticated() ? 
                        <>
                            <button onClick={topbarPromptAlert}>Request assistance</button>
                            <button onClick={navigateOrderSummary}>Your orders</button>
                            <button onClick={logoutPage}>Log out</button>
                        </>
                        :
                        <button onClick={logoutPage}>Log in</button>
                }
            </div>
            <div className="menu-content">
                <div className="menu-header">
                    <div className="menu-title">
                        <div className="the-text">THE</div>
                        <div className="menu-text">MENU</div>
                    </div>

                    <div className="category-tabs">
                        {categories.map(category => {
                            const items = getItemsByCategory(category.id);
                            return items.length > 0 ? (
                                <button key={category.id} className="tab" onClick={() => scrollToSection(category.id)}>
                                    {category.name.toUpperCase()}
                                </button>
                            ) : null;
                        })}
                    </div>

                    <div className="dietary-info">
                        {dietary.map(diet => (
                            <div key={diet.id} className="dietary-item">
                                <span className="emoji">{dietaryEmojiMap[diet.name.toLowerCase()] || '🍽️'}</span>
                                <span>{diet.name}</span>
                            </div>
                        ))}
                    </div>
                </div>

                <div className='filter'>
                    <div className='search-container'>
                        <input
                            type='text'
                            placeholder='Search menu items by name...'
                            value={searchTerm}
                            onChange={(e) => setSearchTerm(e.target.value)}
                            className='search-bar'
                            aria-label='Search menu items'
                        />
                        {searchTerm && (
                            <button
                                className='search-clear-btn'
                                onClick={() => setSearchTerm('')}
                                aria-label='Clear search'
                            >
                                ×
                            </button>
                        )}
                    </div>

                    <button className='filter-toggle-btn' onClick={toggleFilterDropdown}>
                        Filter {(selectedDietaryRestrictions.length + selectedAllergens.length) > 0 && `(${selectedDietaryRestrictions.length + selectedAllergens.length})`}
                    </button>

                    {showFilterDropdown && (
                        <div className='filter-dropdown'>
                            <div className='filter-dropdown-header'>
                                <h3>Filter by Dietary Restrictions</h3>
                                {(selectedDietaryRestrictions.length > 0 || selectedAllergens.length > 0) && (
                                    <button className='clear-all-btn' onClick={clearAllFilters}>
                                        Clear All
                                    </button>
                                )}
                            </div>

                            <div className='filter-options'>
                                {dietary.length === 0 ? (
                                    <div className='no-options'>No dietary restrictions available</div>
                                ) : (
                                    dietary.map(diet => (
                                        <label key={diet.id} className='filter-option'>
                                            <input
                                                type='checkbox'
                                                checked={selectedDietaryRestrictions.includes(diet.id)}
                                                onChange={() => handleDietaryToggle(diet.id)}
                                            />
                                            <span className='diet-emoji'>{dietaryEmojiMap[diet.name.toLowerCase()] || '🍽️'}</span>
                                            <span>{diet.name}</span>
                                        </label>
                                    ))
                                )}
                            </div>

                            <div className='filter-dropdown-header' style={{ marginTop: '15px' }}>
                                <h3>Exclude Allergens</h3>
                            </div>

                            <div className='filter-options'>
                                {allergens.length === 0 ? (
                                    <div className='no-options'>No allergens available</div>
                                ) : (
                                    allergens.map(allergen => (
                                        <label key={allergen.id} className='filter-option'>
                                            <input
                                                type='checkbox'
                                                checked={selectedAllergens.includes(allergen.id)}
                                                onChange={() => handleAllergenToggle(allergen.id)}
                                            />
                                            <span>🚫</span>
                                            <span>{allergen.name}</span>
                                        </label>
                                    ))
                                )}
                            </div>

                            <button className='apply-filter-btn' onClick={toggleFilterDropdown}>
                                Apply Filters
                            </button>
                        </div>
                    )}

                    {(selectedDietaryRestrictions.length > 0 || selectedAllergens.length > 0) && (
                        <div className='active-filters'>
                            {selectedDietaryRestrictions.length > 0 && (
                                <>
                                    <span>Showing: </span>
                                    {dietary
                                        .filter(d => selectedDietaryRestrictions.includes(d.id))
                                        .map(diet => (
                                            <button key={diet.id} className='filter-tag' onClick={() => handleDietaryToggle(diet.id)}>
                                                <span className='diet-emoji'>{dietaryEmojiMap[diet.name.toLowerCase()] || '🍽️'}</span>
                                                {diet.name}
                                                <button>
                                                    ×
                                                </button>
                                            </button>
                                        ))}
                                </>
                            )}
                            {selectedAllergens.length > 0 && (
                                <>
                                    <span>Excluding: </span>
                                    {allergens
                                        .filter(a => selectedAllergens.includes(a.id))
                                        .map(allergen => (
                                            <button key={allergen.id} className='filter-tag' onClick={() => handleAllergenToggle(allergen.id)}>
                                                <span>🚫</span>
                                                {allergen.name}
                                                <button>
                                                    ×
                                                </button>
                                            </button>
                                        ))}
                                </>
                            )}
                        </div>
                    )}
                </div>

                {categories.map(category => {
                    const items = getItemsByCategory(category.id);
                    return items.length > 0 ? (
                        <div key={category.id} className="section" ref={el => sectionRefs.current[category.id] = el}>
                            <div className="section-title-wrapper">
                                <h2 className="section-title">{category.name.toUpperCase()}</h2>
                            </div>
                            {items.map(item => renderMenuItem(item))}
                        </div>
                    ) : null;
                })}
            </div>

            <p>*The recommended calorie intake per day for adults is 2000Kcals ♀️ and 2500Kcals ♂️</p>

            {orderItemCount > 0 && (
                <button className="order-bar" onClick={() => setIsOrderOpen(true)}>
                    <div className="order-bar-left">
                        <span className="order-bar-title">Your Order</span>
                        <span className="order-bar-items">{orderItemCount} items</span>
                    </div>
                    <div className="order-bar-right">
                        <span className="order-bar-total">{formatPrice(orderTotalPrice)}</span>
                        <span className="order-bar-calories">{orderTotalCalories} kcal</span>
                    </div>
                </button>
            )}

            {isOrderOpen && (
                <div className="order-backdrop" onClick={() => setIsOrderOpen(false)} aria-hidden="true" />
            )}

            <div className={`order-drawer ${isOrderOpen ? 'open' : ''}`}>
                <div className="order-drawer-header">
                    <h3>Your Order</h3>
                    <button className="order-close-btn" onClick={() => setIsOrderOpen(false)} aria-label="Close order">
                        ×
                    </button>
                </div>

                <div className="order-drawer-body">
                    {orderItems.length === 0 ? (
                        <div className="order-empty">Your order is empty.</div>
                    ) : (
                        orderItems.map(orderItem => (
                            <div key={orderItem.id} className="order-item">
                                <div className="order-item-main">
                                    <div className="order-item-title">{orderItem.name}</div>
                                    <div className="order-item-price">
                                        {formatPrice(orderItem.price * orderItem.quantity)}
                                    </div>
                                </div>
                                <div className="order-item-meta">
                                    <span>{orderItem.calories * orderItem.quantity} kcal</span>
                                </div>
                                <div className="order-qty-controls">
                                    <button onClick={() => updateQuantity(orderItem.id, -1)} aria-label={`Decrease ${orderItem.name}`}>
                                        −
                                    </button>
                                    <span>{orderItem.quantity}</span>
                                    <button onClick={() => updateQuantity(orderItem.id, 1)} aria-label={`Increase ${orderItem.name}`}>
                                        +
                                    </button>
                                </div>
                            </div>
                        ))
                    )}
                </div>

                <div className="order-drawer-footer">
                    <div className="order-summary-row">
                        <span>Total:</span>
                        <span>{formatPrice(orderTotalPrice)}</span>
                    </div>
                    <div className="order-summary-row">
                        <span>Calories:</span>
                        <span>{orderTotalCalories} kcal</span>
                    </div>

                    <div className="order-note-row">
                        <input
                            id="order-note"
                            type="text"
                            value={customerNote}
                            onChange={(e) => {
                                setCustomerNote(e.target.value);
                            }}
                            placeholder="Enter note"
                        >
                        </input>
                    </div>

                    <div className="order-footer-actions">
                        <div className="table-selector">
                            <label htmlFor="table-number">Select Table</label>
                            <input
                                id="table-number"
                                type="number"
                                min="1"
                                max="20"
                                value={tableNumber}
                                onChange={(e) => {
                                    const value = e.target.value;
                                    if (value === '' || (!isNaN(value) && parseInt(value) >= 0)) {
                                        setTableNumber(value);
                                    }
                                }}
                                onBlur={(e) => {
                                    const value = e.target.value;
                                    if (value === '' || isNaN(value) || parseInt(value) < 1) {
                                        setTableNumber('1');
                                    } else {
                                        const num = Math.min(20, parseInt(value));
                                        setTableNumber(String(num));
                                    }
                                }}
                                placeholder="1-20"
                            />
                        </div>

                        <button className="order-clear-btn" onClick={clearOrder} disabled={orderItems.length === 0}>
                            Clear
                        </button>

                        <button
                            className="order-checkout-btn"
                            disabled={orderItems.length === 0 || !tableNumber || isNaN(tableNumber) || parseInt(tableNumber) < 1 || orderLoading}
                            onClick={placeOrder}
                        >
                            {orderLoading ? 'Placing...' : 'Place Order'}
                        </button>
                    </div>
                </div>
            </div>
            {selectedImage && (
                <div 
                    className="zoomed-image-overlay" 
                    onClick={() => setSelectedImage(null)}
                >
                    <img
                        className="zoomed-image"
                        src={selectedImage}
                        onClick={() => setSelectedImage(null)}
                    />
                </div>
            )}
        </div>
    );
}

export default Menu;
