import React, { useRef, useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import './Menu.css';
import { getAllMenuItems, getAllCategories, getAllDietaryRestrictions, getAllAllergens } from '../services/menuService';
import { verifyToken } from '../services/loginService';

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
        // If no filters selected, show all items
        if (selectedDietaryRestrictions.length === 0) return true;
        
        // If item has no dietary restrictions, don't show it when filters are active
        if (!item.dietaryRestrictions || item.dietaryRestrictions.length === 0) return false;
        
        // Check if item has ALL of the selected dietary restrictions (AND logic)
        const itemDietaryIds = item.dietaryRestrictions.map(restriction => restriction.id);
        return selectedDietaryRestrictions.every(selectedId => 
            itemDietaryIds.includes(selectedId)
        );
    };

    // Check if item should be excluded based on allergen filters
    const itemMatchesAllergenFilter = (item) => {
        // If no allergen filters selected, show all items
        if (selectedAllergens.length === 0) return true;
        
        // If item has no allergens, it's safe to show
        if (!item.allergens || item.allergens.length === 0) return true;
        
        // Exclude item if it contains ANY of the selected allergens (exclude logic)
        const itemAllergenIds = item.allergens.map(allergen => allergen.id);
        return !selectedAllergens.some(selectedId => 
            itemAllergenIds.includes(selectedId)
        );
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
            return null; // No emoji if no dietary restriction
        }

        const restrictionNames = dietaryRestrictions.map(r => r.name.toLowerCase());

        for (const name of restrictionNames) {
            if (dietaryEmojiMap[name]) {
                return dietaryEmojiMap[name];
            }
        }
        return null;
    };

    // Helper function to format allergens
    const formatAllergens = (allergens) => {
        if (!allergens || allergens.length === 0) {
            return '';
        }
        return 'contains: ' + allergens.map(a => a.name.toLowerCase()).join(', ') + ' 🌾';
    };

    // Helper function to format price
    const formatPrice = (price) => {
        return `£${Number(price).toFixed(0)}`;
    };

    // Helper function to format calories
    const formatCalories = (calories) => {
        return `(${calories} kcal)`;
    };

    // Add item to order or increment quantity if already in order
    const addToOrder = async (item) => {
        // Check if user is authenticated by verifying token with backend
        const isValid = await verifyToken();
        
        if (!isValid) {
            // Redirect to customer login page if token is invalid/expired
            navigate('/customer-login');
            return;
        }

        // User is authenticated - add item to order
        setOrderItems(prev => {
            const existing = prev.find(orderItem => orderItem.id === item.id);
            if (existing) {
                // Item already in order - increment quantity
                return prev.map(orderItem =>
                    orderItem.id === item.id
                        ? { ...orderItem, quantity: orderItem.quantity + 1 }
                        : orderItem
                );
            }
            // New item - add to order with quantity 1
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
            if (nextQuantity <= 0) return []; // Remove item if quantity reaches 0
            return { ...orderItem, quantity: nextQuantity };
        }));
    };

    // Clear all items from order and close the drawer
    const clearOrder = () => {
        setOrderItems([]);
        setIsOrderOpen(false);
    };

    // Calculate order totals
    const orderItemCount = orderItems.reduce((sum, item) => sum + item.quantity, 0);
    const orderTotalPrice = orderItems.reduce((sum, item) => sum + item.price * item.quantity, 0);
    const orderTotalCalories = orderItems.reduce((sum, item) => sum + item.calories * item.quantity, 0);

    // Filter items by category ID, dietary restrictions, and search term
    const getItemsByCategory = (categoryId) => {
        return menuItems.filter(item => {
            const matchesCategory = item.menuCategory && item.menuCategory.id === categoryId;
            const matchesDietary = itemMatchesDietaryFilter(item);
            const matchesAllergen = itemMatchesAllergenFilter(item);
            const matchesSearch = item.name.toLowerCase().includes(searchTerm.toLowerCase());
            return matchesCategory && matchesDietary && matchesAllergen && matchesSearch;
        });
    };

    // Render a menu item
    const renderMenuItem = (item) => {
        const description = item.description ? item.description.trim() : '';

        return (
            <div key={item.id} className="menu-item">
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

                <button className="add-to-order-btn" onClick={() => addToOrder(item)}>
                    Add to Order
                </button>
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
        // Full-page menu container with background color
        <div className={`menu-container ${orderItemCount > 0 ? 'has-order-bar' : ''}`}>
            {/* Centered content wrapper with bordered container */}
            <div className="menu-content">
                {/* Menu header section with title and navigation */}
                <div className="menu-header">
                    {/* Menu title with decorative lines */}
                    <div className="menu-title">
                        <div className="the-text">THE</div>
                        <div className="menu-text">MENU</div>
                    </div>
                    {/* Category navigation tabs */}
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
                    {/* Dietary information icons */}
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

                            <div className='filter-dropdown-header' style={{marginTop: '15px'}}>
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
                                            <span key={diet.id} className='filter-tag'>
                                                <span className='diet-emoji'>{dietaryEmojiMap[diet.name.toLowerCase()] || '🍽️'}</span>
                                                {diet.name}
                                                <button onClick={() => handleDietaryToggle(diet.id)}>
                                                    ×
                                                </button>
                                            </span>
                                        ))}
                                </>
                            )}
                            {selectedAllergens.length > 0 && (
                                <>
                                    <span>Excluding: </span>
                                    {allergens
                                        .filter(a => selectedAllergens.includes(a.id))
                                        .map(allergen => (
                                            <span key={allergen.id} className='filter-tag'>
                                                <span>🚫</span>
                                                {allergen.name}
                                                <button onClick={() => handleAllergenToggle(allergen.id)}>
                                                    ×
                                                </button>
                                            </span>
                                        ))}
                                </>
                            )}
                        </div>
                    )}
                </div>

                {/* Dynamic category sections */}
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

            {/* Bottom order bar */}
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
            {/* Backdrop overlay */}
            {isOrderOpen && (
                <div className="order-backdrop" onClick={() => setIsOrderOpen(false)} aria-hidden="true" />
            )}
            {/* Order drawer */}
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
                    <div className="order-footer-actions">
                        {/* Table number selector */}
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
                                    // Allow empty string or valid numbers
                                    if (value === '' || (!isNaN(value) && parseInt(value) >= 0)) {
                                        setTableNumber(value);
                                    }
                                }}
                                onBlur={(e) => {
                                    // Validate and fix table number when user leaves input
                                    const value = e.target.value;
                                    if (value === '' || isNaN(value) || parseInt(value) < 1) {
                                        setTableNumber('1'); // Default to table 1
                                    } else {
                                        // Clamp to max 20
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
                        {/* Place Order button */}
                        <button className="order-checkout-btn" disabled={orderItems.length === 0 || !tableNumber || isNaN(tableNumber) || parseInt(tableNumber) < 1}>
                            Place Order
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default Menu;
