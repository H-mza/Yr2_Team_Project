import React, { useRef, useState } from 'react';
import './Menu.css';
import getMenuItems from "../components/rest_calls";

// Menu page component displaying menu items with category navigation
function Menu() {
    const sidesRef = useRef(null);
    const pizzaRef = useRef(null);
    const drinksRef = useRef(null);
    const [loadedFriesDropdownOpen, setLoadedFriesDropdownOpen] = useState(false);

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
                    <button className="tab" onClick={() => scrollToSection(sidesRef)}>SIDES</button>
                    <button className="tab" onClick={() => scrollToSection(pizzaRef)}>PIZZA</button>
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
                        onClick={() => setLoadedFriesDropdownOpen(!loadedFriesDropdownOpen)}
                    >
                        {loadedFriesDropdownOpen ? '▲' : '▼'} Ingredients
                    </button>
                    
                    {/* Ingredients dropdown content */}
                    {loadedFriesDropdownOpen && (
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
                    
                    <button className="add-to-cart-btn">Add to Cart</button>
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
                    <button className="add-to-cart-btn">Add to Cart</button>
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
                        <span className="item-name">Margherita <span className="emoji">🌱</span></span>
                        <span className="item-price">£12</span>
                    </div>
                    <div className="item-description">Classic tomato sauce mozzarella and fresh basil</div>
                    <div className="item-info-row">
                        <div className="item-allergens">contains: gluten, dairy 🌾</div>
                        <div className="item-calories">(75 kcal)</div>
                    </div>
                    <button className="add-to-cart-btn">Add to Cart</button>
                </div>

                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Pepperoni <span className="emoji">🍗</span></span>
                        <span className="item-price">£12</span>
                    </div>
                    <div className="item-description">Tomato sauce mozzarella and spicy pepperoni</div>
                    <div className="item-info-row">
                        <div className="item-allergens">contains: gluten, dairy 🌾</div>
                        <div className="item-calories">(60 kcal)</div>
                    </div>
                    <button className="add-to-cart-btn">Add to Cart</button>
                </div>

                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">BBQ Chicken <span className="emoji">🍗</span></span>
                        <span className="item-price">£12</span>
                    </div>
                    <div className="item-description">BBQ sauce topped with grilled chicken and mozzarella</div>
                    <div className="item-info-row">
                        <div className="item-allergens">contains: gluten, dairy 🌾</div>
                        <div className="item-calories">(82 kcal)</div>
                    </div>
                    <button className="add-to-cart-btn">Add to Cart</button>
                </div>

                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Margherita <span className="emoji">🌱</span></span>
                        <span className="item-price">£12</span>
                    </div>
                    <div className="item-description">Classic tomato sauce mozzarella and fresh basil</div>
                    <div className="item-info-row">
                        <div className="item-allergens">contains: gluten, dairy 🌾</div>
                        <div className="item-calories">(83 kcal)</div>
                    </div>
                    <button className="add-to-cart-btn">Add to Cart</button>
                </div>

                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Pepperoni <span className="emoji">🍗</span></span>
                        <span className="item-price">£12</span>
                    </div>
                    <div className="item-description">Tomato sauce mozzarella and spicy pepperoni</div>
                    <div className="item-info-row">
                        <div className="item-allergens">contains: gluten, dairy 🌾</div>
                        <div className="item-calories">(60 kcal)</div>
                    </div>
                    <button className="add-to-cart-btn">Add to Cart</button>
                </div>

                {/* Menu item entry */}
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">BBQ Chicken <span className="emoji">🍗</span></span>
                        <span className="item-price">£12</span>
                    </div>
                    <div className="item-description">BBQ sauce topped with grilled chicken and mozzarella</div>
                    <div className="item-info-row">
                        <div className="item-allergens">contains: gluten, dairy 🌾</div>
                        <div className="item-calories">(82 kcal)</div>
                    </div>
                    <button className="add-to-cart-btn">Add to Cart</button>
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
                    <button className="add-to-cart-btn">Add to Cart</button>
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
                    <button className="add-to-cart-btn">Add to Cart</button>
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
                    <button className="add-to-cart-btn">Add to Cart</button>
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
                    <button className="add-to-cart-btn">Add to Cart</button>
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
                    <button className="add-to-cart-btn">Add to Cart</button>
                </div>
            </div>
            </div>
        </div>
    );
}

export default Menu;
