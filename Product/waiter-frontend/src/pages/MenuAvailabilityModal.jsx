import React, { useEffect, useState, useMemo } from 'react';
import './MenuAvailabilityModal.css';

function MenuAvailabilityModal({ 
    isOpen, 
    onClose, 
    menu, c, a, d, 
    onSave, 
    addNewMenuItem
}) {
    const [menuData, setMenuData] = useState([]);
    const [displayMenuData, setDisplayMenuData] = useState([]);
    const [categories, setCategories] = useState([]);
    const [allergens, setAllergens] = useState([]);
    const [dietaryRestrictions, setDietaryRestrictions] = useState([]);

    const [changedImages, setChangedImages] = useState({});
    const [changedMenuCategories, setChangedMenuCategories] = useState({})
    const [addedAllergens, setAddedAllergens] = useState({});
    const [addedDietaryRestrictions, setAddedDietaryRestrictions] = useState({});
    const [removedAllergens, setRemovedAllergens] = useState({});
    const [removedDietaryRestrictions, setRemovedDietaryRestrictions] = useState({});
    const [deletedItemIds, setDeletedItemIds] = useState(new Set());

    const [newItem, setNewItem] = useState({
        name: '',
        description: '',
        price: '',
        costToCreate: '',
        calories: '',
        stock: '',
        imageFile: null,
        menuCategory: null,
        allergens: [],
        dietaryRestrictions: [],
    });
    const isNewItemValid = () => {
        return (
            newItem.name &&
            newItem.description &&
            newItem.price &&
            newItem.costToCreate &&
            newItem.calories &&
            newItem.stock &&
            newItem.menuCategory
        );
    };
    const changeNewItem = (field, value) => {
        setNewItem(prev => ({ ...prev, [field]: value }));
    };
    const addNewItem = () => {
        if (!isNewItemValid()) {
            return;
        }
        addNewMenuItem(newItem);
        setNewItem({
            name: '',
            description: '',
            price: '',
            costToCreate: '',
            calories: '',
            stock: '',
            imageFile: null,
            menuCategory: null,
            allergens: [],
            dietaryRestrictions: [],
        })
    }
    
    useEffect(() => {
        setCategories(c);
    }, [c]);

    useEffect(() => {
        setAllergens(a);
    }, [a]);

    useEffect(() => {
        setDietaryRestrictions(d);
    }, [d]);

    useEffect(() => {
        setMenuData(prevMenuData => {
            const prevMenuDataMap = new Map(prevMenuData.map(i => [i.id, i]));
            return menu.map(item => {
                const prev = prevMenuDataMap.get(item.id) || {};
                return {
                    ...item,
                    ...prev
                };
            });
        });
    }, [menu, allergens, dietaryRestrictions]);

    useEffect(() => {
        setDisplayMenuData(_prevMenuData => {
            return menuData
                .filter(item => !deletedItemIds.has(item.id))
                .map(item => {
                    let itemAllergens = [...item.allergens];
                    let itemDietaryRestrictions = [...item.dietaryRestrictions];

                    if (removedAllergens[item.id]) {
                        itemAllergens = itemAllergens.filter(a => !removedAllergens[item.id].has(a.id));
                    }
                    if (removedDietaryRestrictions[item.id]) {
                        itemDietaryRestrictions = itemDietaryRestrictions.filter(d => !removedDietaryRestrictions[item.id].has(d.id));
                    }
                    if (addedAllergens[item.id]) {
                        for (a of allergens) {
                            if (addedAllergens[item.id].has(a.id)) itemAllergens.push(a);
                        }
                    }
                    if (addedDietaryRestrictions[item.id]) {
                        for (a of dietaryRestrictions) {
                            if (addedDietaryRestrictions[item.id].has(a.id)) itemDietaryRestrictions.push(a);
                        }
                    }
                    return {
                        ...item,
                        menuCategory: changedMenuCategories[item.id] || item.menuCategory,
                        allergens: itemAllergens,
                        dietaryRestrictions: itemDietaryRestrictions
                    };
                });
        });
    }, [menuData, changedImages, changedMenuCategories, addedAllergens, addedDietaryRestrictions, removedAllergens, removedDietaryRestrictions, deletedItemIds]);

    const groupedMenu = useMemo(() => {
        if (!Array.isArray(displayMenuData)) return [];
        if (displayMenuData[0]?.items) return displayMenuData;
        const grouped = [];
        const map = new Map();
        for (const item of displayMenuData) {
            const cat = typeof item.menuCategory === 'object'
                ? item.menuCategory
                : { id: item.menuCategory || 0, name: String(item.menuCategory || 'Uncategorized'), displayOrder: 0 };
            if (!map.has(cat.id)) {
                const group = { category: cat.name, items: [], displayOrder: Number(cat.displayOrder) || 0 };
                grouped.push(group);
                map.set(cat.id, group);
            }
            map.get(cat.id).items.push(item);
        }
        return grouped.sort((a, b) => a.displayOrder - b.displayOrder);
    }, [displayMenuData]);
    
    const handleClose = () => {
        setChangedImages({});
        setChangedMenuCategories({});
        setAddedAllergens({});
        setAddedDietaryRestrictions({});
        setRemovedAllergens({});
        setRemovedDietaryRestrictions({});
        setDeletedItemIds(new Set());
        onClose();
    }

    const handleSave = () => {
        if (onSave) onSave(
            menuData, 
            changedImages, 
            changedMenuCategories, 
            addedAllergens, 
            addedDietaryRestrictions, 
            removedAllergens, 
            removedDietaryRestrictions, 
            deletedItemIds
        );
        else console.log('Saving menu availability:', menuData);
        setMenuData(displayMenuData);
        handleClose();
    };

    const changeItemCategory = (itemId, categoryId) => {
        const category = categories.find(c => c.id === Number(categoryId));
        setChangedMenuCategories((prev) => ({
            ...prev,
            [itemId]: category
        }));
    }

    const changeRemoveItemAllergen = (itemId, allergenId) => {
        if (addedAllergens[itemId]?.has(allergenId)) {
            setAddedAllergens((prev) => {
                const newSet = new Set(prev[itemId] || []);
                newSet.delete(allergenId);
                if (newSet.size === 0) {
                    const { [itemId]: _, ...rest } = prev;
                    return rest;
                }
                return { ...prev, [itemId]: newSet };
            });
        } else {
            setRemovedAllergens((prev) => {
                const newSet = new Set(prev[itemId] || []);
                newSet.add(allergenId);
                return { ...prev, [itemId]: newSet };
            });
        }
    }

    const changeRemoveItemDietaryRestriction = (itemId, dietaryRestrictionId) => {
        if (addedDietaryRestrictions[itemId]?.has(dietaryRestrictionId)) {
            setAddedDietaryRestrictions((prev) => {
                const newSet = new Set(prev[itemId] || []);
                newSet.delete(dietaryRestrictionId);
                if (newSet.size === 0) {
                    const { [itemId]: _, ...rest } = prev;
                    return rest;
                }
                return { ...prev, [itemId]: newSet };
            });
        } else {
            setRemovedDietaryRestrictions((prev) => {
                const newSet = new Set(prev[itemId] || []);
                newSet.add(dietaryRestrictionId);
                return { ...prev, [itemId]: newSet };
            });
        }
    }

    const changeAddItemAllergen = (itemId, allergenId) => {
        if (removedAllergens[itemId]?.has(allergenId)) {
            setRemovedAllergens((prev) => {
                const newSet = new Set(prev[itemId] || []);
                newSet.delete(allergenId);
                if (newSet.size === 0) {
                    const { [itemId]: _, ...rest } = prev;
                    return rest;
                }
                return { ...prev, [itemId]: newSet };
            });
        } else {
            setAddedAllergens((prev) => {
                const newSet = new Set(prev[itemId] || []);
                newSet.add(allergenId);
                return { ...prev, [itemId]: newSet };
            });
        }
    }

    const changeAddItemDietaryRestriction = (itemId, dietaryRestrictionId) => {
        if (removedDietaryRestrictions[itemId]?.has(dietaryRestrictionId)) {
            setRemovedDietaryRestrictions((prev) => {
                const newSet = new Set(prev[itemId] || []);
                newSet.delete(dietaryRestrictionId);
                if (newSet.size === 0) {
                    const { [itemId]: _, ...rest } = prev;
                    return rest;
                }
                return { ...prev, [itemId]: newSet };
            });
        } else {
            setAddedDietaryRestrictions((prev) => {
                const newSet = new Set(prev[itemId] || []);
                newSet.add(dietaryRestrictionId);
                return { ...prev, [itemId]: newSet };
            });
        }
    }

    if (!isOpen) return null;

    return (
        <div className="menu-availability-overlay" onClick={handleClose}>
            <div className="menu-availability-container" onClick={(e) => e.stopPropagation()}>

                <header className="menu-availability-header">
                    <h2>Edit Menu</h2>
                    <div className="menu-availability-header-actions">
                        <button className="menu-availability-btn-primary" onClick={handleSave}>
                            Save Changes
                        </button>
                        <button className="menu-availability-btn-secondary" onClick={handleClose}>
                            Close
                        </button>
                    </div>
                </header>

                <div className="menu-availability-body">
                    <table className="menu-availability-table">
                        <thead>
                            <tr>
                                <th>Image</th>
                                <th>Name</th>
                                <th>Description</th>
                                <th>Price</th>
                                <th>Production cost</th>
                                <th>Calories</th>
                                <th>Stock</th>
                                <th>Category</th>
                                <th>Allergens</th>
                                <th>Dietary</th>
                                <th></th>
                            </tr>
                        </thead>
                        <tbody>
                            {groupedMenu.map((category) => (
                                <React.Fragment key={category.category}>
                                    <tr className="menu-availability-category-row">
                                        <td colSpan={12}>{category.category}</td>
                                    </tr>

                                    {(category.items || []).map((item) => (
                                        <tr key={item.id} className="menu-availability-item-row">
                                            <td className="menu-availability-item-image">
                                                <img src={changedImages[item.id] ? URL.createObjectURL(changedImages[item.id]) : item.imageUrl} />
                                                <input
                                                    id={"menu-image-upload-button-" + item.id}
                                                    style={{display: "none"}}
                                                    type="file"
                                                    accept="image/*"
                                                    onChange={(e) => {
                                                        const file = e.target.files[0];
                                                        if (file) {
                                                            setChangedImages(prev => ({
                                                                ...prev,
                                                                [item.id]: file
                                                            }));
                                                        }
                                                    }}
                                                />
                                                <button
                                                    onClick={() => document.getElementById("menu-image-upload-button-" + item.id).click()}
                                                >
                                                    Change
                                                </button>
                                            </td>
                                            <td className="menu-availability-item-name">
                                                <textarea
                                                    type="text"
                                                    value={item.name || ""}
                                                    onChange={(e) => {
                                                        const newMenuData = menuData.map((i) =>
                                                            i.id === item.id ? { ...i, name: e.target.value } : i
                                                        );
                                                        setMenuData(newMenuData);
                                                    }}
                                                    placeholder="Item name"
                                                />
                                            </td>
                                            <td className="menu-availability-item-description">
                                                <textarea
                                                    type="text"
                                                    value={item.description || ""}
                                                    onChange={(e) => {
                                                        const newMenuData = menuData.map((i) =>
                                                            i.id === item.id ? { ...i, description: e.target.value } : i
                                                        );
                                                        setMenuData(newMenuData);
                                                    }}
                                                    placeholder="Item description"
                                                />
                                            </td>
                                            <td className="menu-availability-item-price">
                                                <input
                                                    type="number"
                                                    min="0"
                                                    value={item.price / 100}
                                                    onChange={(e) => {
                                                        const value = e.target.value;
                                                        if (!isNaN(value) && parseInt(value) >= 0) {
                                                            const newMenuData = menuData.map((i) =>
                                                                i.id === item.id ? { ...i, price: parseInt(value) * 100 } : i
                                                            );
                                                            setMenuData(newMenuData);
                                                        }
                                                    }}
                                                    placeholder="Price"
                                                />
                                            </td>
                                            <td className="menu-availability-item-cost-to-create">
                                                <input
                                                    type="number"
                                                    min="0"
                                                    value={item.costToCreate / 100}
                                                    onChange={(e) => {
                                                        const value = e.target.value;
                                                        if (!isNaN(value) && parseInt(value) >= 0) {
                                                            const newMenuData = menuData.map((i) =>
                                                                i.id === item.id ? { ...i, costToCreate: parseInt(value) * 100 } : i
                                                            );
                                                            setMenuData(newMenuData);
                                                        }
                                                    }}
                                                    placeholder="Cost to create"
                                                />
                                            </td>
                                            <td className="menu-availability-item-calories">
                                                <input
                                                    type="number"
                                                    min="0"
                                                    value={item.calories}
                                                    onChange={(e) => {
                                                        const value = e.target.value;
                                                        if (!isNaN(value) && parseInt(value) >= 0) {
                                                            const newMenuData = menuData.map((i) =>
                                                                i.id === item.id ? { ...i, calories: parseInt(value) } : i
                                                            );
                                                            setMenuData(newMenuData);
                                                        }
                                                    }}
                                                    placeholder="Calories"
                                                />
                                            </td>
                                            <td className="menu-availability-item-stock">
                                                <input
                                                    type="number"
                                                    min="0"
                                                    value={item.stock}
                                                    onChange={(e) => {
                                                        const value = e.target.value;
                                                        if (!isNaN(value) && parseInt(value) >= 0) {
                                                            const newMenuData = menuData.map((i) =>
                                                                i.id === item.id ? { ...i, stock: parseInt(value) } : i
                                                            );
                                                            setMenuData(newMenuData);
                                                        }
                                                    }}
                                                    placeholder="Stock"
                                                />
                                            </td>
                                            <td className="menu-availability-item-menu-category">
                                                <select
                                                    value={item.menuCategory.id}
                                                    onChange={(e) => changeItemCategory(item.id, e.target.value)}
                                                >
                                                    {(categories || []).map(cat => (
                                                        <option key={cat.id} value={cat.id}>
                                                            {cat.name}
                                                        </option>
                                                    ))}
                                                </select>
                                            </td>
                                            <td className="menu-availability-item-allergens">
                                                <div className="menu-availability-item-list-container">
                                                    {(item.allergens || []).map(a => (
                                                        <div key={a.id}>
                                                            <button onClick={() => changeRemoveItemAllergen(item.id, a.id)}>{a.name}</button>
                                                        </div>
                                                    ))}

                                                    <select
                                                        className='option-allergen-dietary'
                                                        value=""
                                                        onChange={(e) => {
                                                            const id = Number(e.target.value)
                                                            const selected = allergens.find(a => a.id === Number(id));
                                                            if (selected) {
                                                                changeAddItemAllergen(item.id, id);
                                                            }
                                                        }}
                                                        defaultValue=""
                                                    >
                                                        <option value="" disabled>Add</option>
                                                        {allergens
                                                            .filter(a => !item.allergens.some(x => x.id === a.id))
                                                            .map(a => (
                                                                <option key={a.id} value={a.id}>{a.name}</option>
                                                            ))}
                                                    </select>
                                                </div>
                                            </td>
                                            <td className="menu-availability-item-dietary-restrictions">
                                                <div className="menu-availability-item-list-container">
                                                    {(item.dietaryRestrictions || []).map(d => (
                                                        <div key={d.id}>
                                                            <button onClick={() => changeRemoveItemDietaryRestriction(item.id, d.id)}>{d.name}</button>
                                                        </div>
                                                    ))}

                                                    <select
                                                        className='option-allergen-dietary'
                                                        value=""
                                                        onChange={(e) => {
                                                            const id = Number(e.target.value)
                                                            const selected = dietaryRestrictions.find(d => d.id === Number(id));
                                                            if (selected) {
                                                                changeAddItemDietaryRestriction(item.id, id);
                                                            }
                                                        }}
                                                        defaultValue=""
                                                    >
                                                        <option value="" disabled>Add</option>
                                                        {dietaryRestrictions
                                                            .filter(d => !item.dietaryRestrictions.some(x => x.id === d.id))
                                                            .map(d => (
                                                                <option key={d.id} value={d.id}>{d.name}</option>
                                                            ))}
                                                    </select>
                                                </div>
                                            </td>
                                            <td className="menu-availability-item-actions">
                                                <button
                                                    onClick={(e) => {
                                                        setDeletedItemIds(prev => new Set(prev).add(item.id));
                                                    }}
                                                >🗑️</button>
                                            </td>
                                        </tr>
                                    ))}
                                </React.Fragment>
                            ))}
                            <tr className="menu-availability-category-row">
                                <td>Add New Item</td>
                                <td>Name</td>
                                <td>Description</td>
                                <td>Price</td>
                                <td>Production cost</td>
                                <td>Calories</td>
                                <td>Stock</td>
                                <td>Category</td>
                                <td>Allergens</td>
                                <td>Dietary</td>
                                <td />
                            </tr>
                            <tr className="menu-availability-item-row">
                                <td>
                                    <input
                                        id="menu-create-image-upload-button"
                                        style={{display: "none"}}
                                        type="file"
                                        accept="image/*"
                                        onChange={(e) => changeNewItem('imageFile', e.target.files[0])}
                                    />
                                    <button
                                        onClick={() => document.getElementById("menu-create-image-upload-button").click()}
                                    >
                                        Change
                                    </button>
                                </td>
                                <td>
                                    <textarea
                                        value={newItem.name}
                                        onChange={(e) => changeNewItem('name', e.target.value)}
                                        placeholder="Name"
                                    />
                                </td>
                                <td>
                                    <textarea
                                        type="text"
                                        value={newItem.description || ""}
                                        onChange={(e) => changeNewItem('description', e.target.value)}
                                        placeholder="Description"
                                    />
                                </td>
                                <td>
                                    <input
                                        type="number"
                                        min="0"
                                        value={newItem.price || ""}
                                        onChange={(e) => changeNewItem('price', e.target.value)}
                                        placeholder="Price"
                                    />
                                </td>
                                <td>
                                    <input
                                        type="number"
                                        min="0"
                                        value={newItem.costToCreate}
                                        onChange={(e) => changeNewItem('costToCreate', e.target.value)}
                                        placeholder="Cost to create"
                                    />
                                </td>
                                <td>
                                    <input
                                        type="number"
                                        min="0"
                                        value={newItem.calories}
                                        onChange={(e) => changeNewItem('calories', e.target.value)}
                                        placeholder="Calories"
                                    />
                                </td>
                                <td>
                                    <input
                                        type="number"
                                        min="0"
                                        value={newItem.stock}
                                        onChange={(e) => changeNewItem('stock', e.target.value)}
                                        placeholder="Stock"
                                    />
                                </td>
                                <td>
                                    <select
                                        className='option-allergen-dietary'
                                        value={newItem.menuCategory?.id || ''}
                                        onChange={(e) => {
                                            const selected = categories.find(c => c.id === Number(e.target.value));
                                            if (selected) {
                                                changeNewItem('menuCategory', selected);
                                            }
                                        }}
                                    >
                                        <option value="" disabled>Category</option>
                                        {categories.map(c => (
                                            <option key={c.id} value={c.id}>{c.name}</option>
                                        ))}
                                    </select>
                                </td>
                                <td>
                                    <div>
                                        {newItem.allergens.map(a => (
                                            <button
                                                key={a.id}
                                                onClick={() => changeNewItem(
                                                    'allergens',
                                                    newItem.allergens.filter(x => x.id !== a.id)
                                                )}
                                            >
                                                {a.name}
                                            </button>
                                        ))}
                                    </div>
                                    <select
                                        className='option-allergen-dietary'
                                        value=""
                                        onChange={(e) => {
                                            const id = Number(e.target.value);
                                            const selected = allergens.find(a => a.id === id);
                                            if (selected) {
                                                changeNewItem('allergens', [...newItem.allergens, selected]);
                                            }
                                        }}
                                    >
                                        <option value="" disabled>Add</option>
                                        {allergens
                                            .filter(a => !newItem.allergens.some(x => x.id === a.id))
                                            .map(a => (
                                                <option key={a.id} value={a.id}>{a.name}</option>
                                            ))}
                                    </select>
                                </td>
                                <td>
                                    <div>
                                        {newItem.dietaryRestrictions.map(d => (
                                            <button
                                                key={d.id}
                                                onClick={() => changeNewItem(
                                                    'dietaryRestrictions',
                                                    newItem.dietaryRestrictions.filter(x => x.id !== d.id)
                                                )}
                                            >
                                                {d.name}
                                            </button>
                                        ))}
                                    </div>
                                    <select
                                        value=""
                                        onChange={(e) => {
                                            const id = Number(e.target.value);
                                            const selected = dietaryRestrictions.find(d => d.id === id);
                                            if (selected) {
                                                changeNewItem('dietaryRestrictions', [...newItem.dietaryRestrictions, selected]);
                                            }
                                        }}
                                    >
                                        <option value="" disabled>Add</option>
                                        {dietaryRestrictions
                                            .filter(d => !newItem.dietaryRestrictions.some(x => x.id === d.id))
                                            .map(d => (
                                                <option key={d.id} value={d.id}>{d.name}</option>
                                            ))}
                                    </select>
                                </td>
                                <td colSpan={3}>
                                    <button
                                        disabled={!isNewItemValid()}
                                        onClick={addNewItem}
                                    >
                                        Add Item
                                    </button>
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </div>

            </div>
        </div>
    );
}

export default MenuAvailabilityModal;
