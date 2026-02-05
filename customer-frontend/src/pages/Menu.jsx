import React, { useRef, useState } from 'react';
import './Menu.css';
import getMenuItems from "../components/rest_calls";

// Menu page component displaying menu items with category navigation
function Menu() {
    const pizzaRef = useRef(null);
    const sidesRef = useRef(null);
    const drinksRef = useRef(null);
    
    // State for all dropdown menus
    const [dropdowns, setDropdowns] = useState({
        loadedFries: false,
        sweetPotatoFries: false,
        margherita: false,
        pepperoni: false,
        bbqChicken: false,
        hawaiian: false,
        vegetarianSupreme: false,
        meatLovers: false,
        cola: false,
        dietCola: false,
        lemonade: false,
        orangeJuice: false,
        water: false
    });

    const toggleDropdown = (itemKey) => {
        setDropdowns(prev => ({
            ...prev,
            [itemKey]: !prev[itemKey]
        }));
    };

    const scrollToSection = (sectionRef) => {
        if (sectionRef.current) {
            sectionRef.current.scrollIntoView({ behavior: 'smooth' });
        }
    };

    return (
        // Full-page menu container with background color
        <div className="menu-container">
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
                    <button className="tab" onClick={() => scrollToSection(pizzaRef)}>PIZZA</button>
                    <button className="tab" onClick={() => scrollToSection(sidesRef)}>SIDES</button>
                    <button className="tab" onClick={() => scrollToSection(drinksRef)}>DRINKS</button>
                </div>
                {/* Dietary information icons */}
                <div className="dietary-info">
                    <div className="dietary-item">
                        <span className="emoji">🌱</span>
                        <span>Vegetarian</span>
                    </div>
                    <div className="dietary-item">
                        <span className="emoji">🥬</span>
                        <span>Vegan</span>
                    </div>
                    <div className="dietary-item">
                        <span className="emoji">🍗</span>
                        <span>Non-Veg</span>
                    </div>
                </div>
            </div>

            {/* Mains */}
            <div className="section" ref={pizzaRef}>
                <div className="section-title-wrapper">
                    <h2 className="section-title">PIZZA</h2>
                </div>
                
                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Margherita<span className="emoji">🌱</span></span>
                        <span className="item-price">£12</span>
                    </div>
                    <div className="item-description">Classic tomato sauce mozzarella and fresh basil</div>
                    <div className="item-info-row">
                        <div className="item-allergens">contains: gluten, dairy 🌾</div>
                        <div className="item-calories">(75 kcal)</div>
                    </div>
                    
                    <button 
                        className="ingredients-toggle-btn"
                        onClick={() => toggleDropdown('margherita')}
                    >
                        {dropdowns.margherita ? '▲' : '▼'} Ingredients
                    </button>
                    
                    {dropdowns.margherita && (
                        <div className="ingredients-dropdown">
                            <ul className="ingredients-list">
                                <li>Pizza dough</li>
                                <li>Tomato sauce</li>
                                <li>Mozzarella cheese</li>
                                <li>Fresh basil</li>
                                <li>Olive oil</li>
                                <li>Salt</li>
                            </ul>
                        </div>
                    )}
                    
                    <button className="add-to-order-btn">Add to Order</button>
                </div>

                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Pepperoni<span className="emoji">🍗</span></span>
                        <span className="item-price">£12</span>
                    </div>
                    <div className="item-description">Tomato sauce mozzarella and spicy pepperoni</div>
                    <div className="item-info-row">
                        <div className="item-allergens">contains: gluten, dairy 🌾</div>
                        <div className="item-calories">(60 kcal)</div>
                    </div>                    
                    <button 
                        className="ingredients-toggle-btn"
                        onClick={() => toggleDropdown('pepperoni')}
                    >
                        {dropdowns.pepperoni ? '▲' : '▼'} Ingredients
                    </button>
                    
                    {dropdowns.pepperoni && (
                        <div className="ingredients-dropdown">
                            <ul className="ingredients-list">
                                <li>Pizza dough</li>
                                <li>Tomato sauce</li>
                                <li>Mozzarella cheese</li>
                                <li>Pepperoni</li>
                                <li>Olive oil</li>
                                <li>Oregano</li>
                            </ul>
                        </div>
                    )}

                    <button className="add-to-order-btn">Add to Order</button>
                </div>

                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">BBQ Chicken<span className="emoji">🍗</span></span>
                        <span className="item-price">£12</span>
                    </div>
                    <div className="item-description">BBQ sauce topped with grilled chicken and mozzarella</div>
                    <div className="item-info-row">
                        <div className="item-allergens">contains: gluten, dairy 🌾</div>
                        <div className="item-calories">(82 kcal)</div>
                    </div>
                    
                    <button 
                        className="ingredients-toggle-btn"
                        onClick={() => toggleDropdown('bbqChicken')}
                    >
                        {dropdowns.bbqChicken ? '▲' : '▼'} Ingredients
                    </button>
                    
                    {dropdowns.bbqChicken && (
                        <div className="ingredients-dropdown">
                            <ul className="ingredients-list">
                                <li>Pizza dough</li>
                                <li>BBQ sauce</li>
                                <li>Grilled chicken</li>
                                <li>Mozzarella cheese</li>
                                <li>Red onion</li>
                                <li>Cilantro</li>
                            </ul>
                        </div>
                    )}
                    
                    <button className="add-to-order-btn">Add to Order</button>
                </div>

                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Hawaiian <span className="emoji">🍗</span></span>
                        <span className="item-price">£13</span>
                    </div>
                    <div className="item-description">Ham pineapple and mozzarella on tomato sauce base</div>
                    <div className="item-info-row">
                        <div className="item-allergens">contains: gluten, dairy 🌾</div>
                        <div className="item-calories">(88 kcal)</div>
                    </div>
                    
                    <button 
                        className="ingredients-toggle-btn"
                        onClick={() => toggleDropdown('hawaiian')}
                    >
                        {dropdowns.hawaiian ? '▲' : '▼'} Ingredients
                    </button>
                    
                    {dropdowns.hawaiian && (
                        <div className="ingredients-dropdown">
                            <ul className="ingredients-list">
                                <li>Pizza dough</li>
                                <li>Tomato sauce</li>
                                <li>Mozzarella cheese</li>
                                <li>Ham</li>
                                <li>Pineapple</li>
                                <li>Oregano</li>
                            </ul>
                        </div>
                    )}
                    
                    <button className="add-to-order-btn">Add to Order</button>
                </div>

                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Vegetarian Supreme <span className="emoji">🌱</span></span>
                        <span className="item-price">£13</span>
                    </div>
                    <div className="item-description">Bell peppers mushrooms olives onions and spinach</div>
                    <div className="item-info-row">
                        <div className="item-allergens">contains: gluten, dairy 🌾</div>
                        <div className="item-calories">(68 kcal)</div>
                    </div>
                    
                    <button 
                        className="ingredients-toggle-btn"
                        onClick={() => toggleDropdown('vegetarianSupreme')}
                    >
                        {dropdowns.vegetarianSupreme ? '▲' : '▼'} Ingredients
                    </button>
                    
                    {dropdowns.vegetarianSupreme && (
                        <div className="ingredients-dropdown">
                            <ul className="ingredients-list">
                                <li>Pizza dough</li>
                                <li>Tomato sauce</li>
                                <li>Mozzarella cheese</li>
                                <li>Bell peppers</li>
                                <li>Mushrooms</li>
                                <li>Black olives</li>
                                <li>Red onions</li>
                                <li>Spinach</li>
                            </ul>
                        </div>
                    )}
                    
                    <button className="add-to-order-btn">Add to Order</button>
                </div>

                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Meat Lovers <span className="emoji">🍗</span></span>
                        <span className="item-price">£14</span>
                    </div>
                    <div className="item-description">Pepperoni Italian sausage bacon and ground beef</div>
                    <div className="item-info-row">
                        <div className="item-allergens">contains: gluten, dairy 🌾</div>
                        <div className="item-calories">(95 kcal)</div>
                    </div>
                    
                    <button 
                        className="ingredients-toggle-btn"
                        onClick={() => toggleDropdown('meatLovers')}
                    >
                        {dropdowns.meatLovers ? '▲' : '▼'} Ingredients
                    </button>
                    
                    {dropdowns.meatLovers && (
                        <div className="ingredients-dropdown">
                            <ul className="ingredients-list">
                                <li>Pizza dough</li>
                                <li>Tomato sauce</li>
                                <li>Mozzarella cheese</li>
                                <li>Pepperoni</li>
                                <li>Italian sausage</li>
                                <li>Bacon</li>
                                <li>Ground beef</li>
                            </ul>
                        </div>
                    )}
                    
                    <button className="add-to-order-btn">Add to Order</button>
                </div>
            </div>

            {/* Sides */}
            <div className="section" ref={sidesRef}>
                <div className="section-title-wrapper">
                    <h2 className="section-title">SIDES</h2>
                </div>
                
                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Loaded Fries <span className="emoji">🌱</span></span>
                        <span className="item-price">£7</span>
                    </div>
                    <div className="item-description">Crispy golden fries lightly salted and served hot</div>
                    <div className="item-info-row">
                        <div className="item-allergens">contains: gluten, dairy 🌾</div>
                        <div className="item-calories">(380 kcal)</div>
                    </div>
                    
                    {/* Ingredients dropdown button */}
                    <button 
                        className="ingredients-toggle-btn"
                        onClick={() => toggleDropdown('loadedFries')}
                    >
                        {dropdowns.loadedFries ? '▲' : '▼'} Ingredients
                    </button>
                    
                    {/* Ingredients dropdown content */}
                    {dropdowns.loadedFries && (
                        <div className="ingredients-dropdown">
                            <ul className="ingredients-list">
                                <li>Potatoes</li>
                                <li>Vegetable oil</li>
                                <li>Cheddar cheese</li>
                                <li>Sour cream</li>
                                <li>Green onions</li>
                                <li>Salt</li>
                                <li>Black pepper</li>
                            </ul>
                        </div>
                    )}
                    
                    <button className="add-to-order-btn">Add to Order</button>
                </div>

                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Sweet Potato Fries <span className="emoji">🥬</span></span>
                        <span className="item-price">£7</span>
                    </div>
                    <div className="item-description">Crispy on the outside soft on the inside with a subtle natural sweetness</div>
                    <div className="item-info-row">
                        <div className="item-allergens">contains: gluten 🌾</div>
                        <div className="item-calories">(320 kcal)</div>
                    </div>
                    
                    <button 
                        className="ingredients-toggle-btn"
                        onClick={() => toggleDropdown('sweetPotatoFries')}
                    >
                        {dropdowns.sweetPotatoFries ? '▲' : '▼'} Ingredients
                    </button>
                    
                    {dropdowns.sweetPotatoFries && (
                        <div className="ingredients-dropdown">
                            <ul className="ingredients-list">
                                <li>Sweet potatoes</li>
                                <li>Vegetable oil</li>
                                <li>Sea salt</li>
                                <li>Paprika</li>
                            </ul>
                        </div>
                    )}
                    
                    <button className="add-to-order-btn">Add to Order</button>
                </div>
            </div>

            {/* Drinks*/}
            <div className="section" ref={drinksRef}>
                <div className="section-title-wrapper">
                    <h2 className="section-title">DRINKS</h2>
                </div>
                
                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Cola</span>
                        <span className="item-price">£3</span>
                    </div>
                    <div className="item-description">Chilled sparkling cola over ice</div>
                    <div className="item-info-row">
                        <div className="item-allergens"></div>
                        <div className="item-calories">(70 kcal)</div>
                    </div>
                    
                    <button 
                        className="ingredients-toggle-btn"
                        onClick={() => toggleDropdown('cola')}
                    >
                        {dropdowns.cola ? '▲' : '▼'} Ingredients
                    </button>
                    
                    {dropdowns.cola && (
                        <div className="ingredients-dropdown">
                            <ul className="ingredients-list">
                                <li>Carbonated water</li>
                                <li>Sugar</li>
                                <li>Caramel color</li>
                                <li>Phosphoric acid</li>
                                <li>Natural flavors</li>
                                <li>Caffeine</li>
                            </ul>
                        </div>
                    )}
                    
                    <button className="add-to-order-btn">Add to Order</button>
                </div>

                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Diet Cola</span>
                        <span className="item-price">£3</span>
                    </div>
                    <div className="item-description">Chilled sparkling cola over ice</div>
                    <div className="item-info-row">
                        <div className="item-allergens"></div>
                        <div className="item-calories">(0 kcal)</div>
                    </div>
                    
                    <button 
                        className="ingredients-toggle-btn"
                        onClick={() => toggleDropdown('dietCola')}
                    >
                        {dropdowns.dietCola ? '▲' : '▼'} Ingredients
                    </button>
                    
                    {dropdowns.dietCola && (
                        <div className="ingredients-dropdown">
                            <ul className="ingredients-list">
                                <li>Carbonated water</li>
                                <li>Aspartame</li>
                                <li>Caramel color</li>
                                <li>Phosphoric acid</li>
                                <li>Natural flavors</li>
                                <li>Caffeine</li>
                            </ul>
                        </div>
                    )}
                    
                    <button className="add-to-order-btn">Add to Order</button>
                </div>

                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Lemonade</span>
                        <span className="item-price">£3</span>
                    </div>
                    <div className="item-description">Refreshing sparkling lemonade served cold</div>
                    <div className="item-info-row">
                        <div className="item-allergens"></div>
                        <div className="item-calories">(110 kcal)</div>
                    </div>
                    
                    <button 
                        className="ingredients-toggle-btn"
                        onClick={() => toggleDropdown('lemonade')}
                    >
                        {dropdowns.lemonade ? '▲' : '▼'} Ingredients
                    </button>
                    
                    {dropdowns.lemonade && (
                        <div className="ingredients-dropdown">
                            <ul className="ingredients-list">
                                <li>Carbonated water</li>
                                <li>Lemon juice</li>
                                <li>Sugar</li>
                                <li>Natural lemon flavor</li>
                                <li>Citric acid</li>
                            </ul>
                        </div>
                    )}
                    
                    <button className="add-to-order-btn">Add to Order</button>
                </div>

                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Orange Juice</span>
                        <span className="item-price">£4</span>
                    </div>
                    <div className="item-description">Freshly squeezed orange juice</div>
                    <div className="item-info-row">
                        <div className="item-allergens"></div>
                        <div className="item-calories">(120 kcal)</div>
                    </div>
                    
                    <button 
                        className="ingredients-toggle-btn"
                        onClick={() => toggleDropdown('orangeJuice')}
                    >
                        {dropdowns.orangeJuice ? '▲' : '▼'} Ingredients
                    </button>
                    
                    {dropdowns.orangeJuice && (
                        <div className="ingredients-dropdown">
                            <ul className="ingredients-list">
                                <li>Fresh orange juice</li>
                                <li>Pulp</li>
                            </ul>
                        </div>
                    )}
                    
                    <button className="add-to-order-btn">Add to Order</button>
                </div>

                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Water (Still / Sparkling)</span>
                        <span className="item-price">£3</span>
                    </div>
                    <div className="item-description">Chilled still or sparkling water</div>
                    <div className="item-info-row">
                        <div className="item-allergens"></div>
                        <div className="item-calories">(0 kcal)</div>
                    </div>
                    
                    <button 
                        className="ingredients-toggle-btn"
                        onClick={() => toggleDropdown('water')}
                    >
                        {dropdowns.water ? '▲' : '▼'} Ingredients
                    </button>
                    
                    {dropdowns.water && (
                        <div className="ingredients-dropdown">
                            <ul className="ingredients-list">
                                <li>Purified water</li>
                                <li>Natural minerals</li>
                            </ul>
                        </div>
                    )}
                    
                    <button className="add-to-order-btn">Add to Order</button>
                </div>
            </div>
            </div>
            <p1>*An average adult consumes 2000 calories</p1>
        </div>
    );
}

export default Menu;
