import React, { useRef } from 'react';
import './Menu.css';
import getMenuItems from "../components/rest_calls";

function Menu() {
    const sidesRef = useRef(null);
    const pizzaRef = useRef(null);
    const drinksRef = useRef(null);

    const scrollToSection = (sectionRef) => {
        if (sectionRef.current) {
            sectionRef.current.scrollIntoView({ behavior: 'smooth' });
        }
    };

    return (
        <div className="menu-container">
            <div className="menu-content">
            <div className="menu-header">
                <div className="menu-title">
                    <div className="the-text">THE</div>
                    <div className="menu-text">MENU</div>
                </div>
                <div className="category-tabs">
                    <button className="tab" onClick={() => scrollToSection(sidesRef)}>SIDES</button>
                    <button className="tab" onClick={() => scrollToSection(pizzaRef)}>PIZZA</button>
                    <button className="tab" onClick={() => scrollToSection(drinksRef)}>DRINKS</button>
                </div>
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

            {/* SIDES SECTION */}
            <div className="section" ref={sidesRef}>
                <h2 className="section-title">SIDES</h2>
                
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Loaded Fries <span className="emoji">🌱</span></span>
                        <span className="item-price">£7</span>
                    </div>
                    <div className="item-description">Crispy golden fries lightly salted and served hot</div>
                    <div className="item-allergens">contains: gluten, dairy 🌾</div>
                </div>

                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Sweet Potato Fries <span className="emoji">🥬</span></span>
                        <span className="item-price">£7</span>
                    </div>
                    <div className="item-description">Crispy on the outside soft on the inside with a subtle natural sweetness</div>
                    <div className="item-allergens">contains: gluten 🌾</div>
                </div>
            </div>

            {/* PIZZA SECTION */}
            <div className="section" ref={pizzaRef}>
                <h2 className="section-title">PIZZA</h2>
                
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Margherita <span className="emoji">🌱</span></span>
                        <span className="item-price">£12</span>
                    </div>
                    <div className="item-description">Classic tomato sauce mozzarella and fresh basil</div>
                    <div className="item-allergens">contains: gluten, dairy 🌾</div>
                </div>

                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Pepperoni <span className="emoji">🍗</span></span>
                        <span className="item-price">£12</span>
                    </div>
                    <div className="item-description">Tomato sauce mozzarella and spicy pepperoni</div>
                    <div className="item-allergens">(60 kcal)<br />contains: gluten, dairy 🌾</div>
                </div>

                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">BBQ Chicken <span className="emoji">🍗</span></span>
                        <span className="item-price">£12</span>
                    </div>
                    <div className="item-description">BBQ sauce topped with grilled chicken and mozzarella</div>
                    <div className="item-allergens">(82 kcal)<br />contains: gluten, dairy 🌾</div>
                </div>

                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Margherita <span className="emoji">🌱</span></span>
                        <span className="item-price">£12</span>
                    </div>
                    <div className="item-description">Classic tomato sauce mozzarella and fresh basil</div>
                    <div className="item-allergens">(83 kcal)<br />contains: gluten, dairy 🌾</div>
                </div>

                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Pepperoni <span className="emoji">🍗</span></span>
                        <span className="item-price">£12</span>
                    </div>
                    <div className="item-description">Tomato sauce mozzarella and spicy pepperoni</div>
                    <div className="item-allergens">contains: gluten, dairy 🌾</div>
                </div>

                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">BBQ Chicken <span className="emoji">🍗</span></span>
                        <span className="item-price">£12</span>
                    </div>
                    <div className="item-description">BBQ sauce topped with grilled chicken and mozzarella</div>
                    <div className="item-allergens">contains: gluten, dairy 🌾</div>
                </div>
            </div>

            {/* DRINKS SECTION */}
            <div className="section" ref={drinksRef}>
                <h2 className="section-title">DRINKS</h2>
                
                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Cola</span>
                        <span className="item-price">£3</span>
                    </div>
                    <div className="item-description">Chilled sparkling cola over ice</div>
                    <div className="item-allergens">(70 kcal)</div>
                </div>

                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Diet Cola</span>
                        <span className="item-price">£3</span>
                    </div>
                    <div className="item-description">Chilled sparkling cola over ice</div>
                </div>

                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Lemonade</span>
                        <span className="item-price">£3</span>
                    </div>
                    <div className="item-description">Refreshing sparkling lemonade served cold</div>
                </div>

                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Orange Juice</span>
                        <span className="item-price">£4</span>
                    </div>
                    <div className="item-description">Freshly squeezed orange juice</div>
                </div>

                <div className="menu-item">
                    <div className="item-header">
                        <span className="item-name">Water (Still / Sparkling)</span>
                        <span className="item-price">£3</span>
                    </div>
                    <div className="item-description">Chilled still or sparkling water</div>
                    <div className="item-allergens">(0 kcal)</div>
                </div>
            </div>
            </div>
        </div>
    );
}

export default Menu;
