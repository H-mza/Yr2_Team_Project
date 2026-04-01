import React, { useCallback, useEffect, useMemo, useState } from 'react';
import './ManagerMenuEditorModal.css';

function penceFromPoundsInput(str) {
    const n = parseFloat(String(str).replace(/[^0-9.-]/g, ''));
    if (Number.isNaN(n) || n < 0) return null;
    return Math.round(n * 100);
}

function poundsStrFromPence(pence) {
    if (pence == null || Number.isNaN(Number(pence))) return '';
    return (Number(pence) / 100).toFixed(2);
}

/** Minimum price (pence) for ≥60% gross margin on selling price: (price − cost) / price ≥ 0.6. */
function minPricePenceForSixtyPercentMargin(costPence) {
    const c = Number(costPence);
    if (!Number.isFinite(c) || c <= 0) return null;
    return Math.ceil(c / 0.4);
}

function MenuItemMarginPanel({ pricePounds, costPounds, fallbackCostPence, onApplyMinimum }) {
    const fromForm = costPounds.trim() === '' ? null : penceFromPoundsInput(costPounds);
    const costPence =
        fromForm != null ? fromForm : fallbackCostPence != null ? fallbackCostPence : null;
    const minPence = minPricePenceForSixtyPercentMargin(costPence);
    const pricePence = penceFromPoundsInput(pricePounds);
    const belowFloor =
        minPence != null &&
        pricePence != null &&
        pricePence > 0 &&
        pricePence < minPence;
    const marginPct =
        pricePence != null &&
        pricePence > 0 &&
        costPence != null &&
        costPence >= 0
            ? ((pricePence - costPence) / pricePence) * 100
            : null;

    if (minPence == null && marginPct == null) return null;

    return (
        <div
            className={
                'manager-menu-margin-panel' +
                (belowFloor ? ' manager-menu-margin-panel--below' : '')
            }
        >
            {minPence != null ? (
                <p className="manager-menu-margin-line">
                    <strong>60% margin floor:</strong> charge at least £{poundsStrFromPence(minPence)}{' '}
                    (gross margin on selling price vs cost).
                </p>
            ) : null}
            {marginPct != null ? (
                <p className="manager-menu-margin-line">Current gross margin: {marginPct.toFixed(1)}%</p>
            ) : null}
            {belowFloor ? (
                <p className="manager-menu-margin-line manager-menu-margin-warning" role="status">
                    Price is below the 60% floor — increase price or reduce cost.
                </p>
            ) : null}
            {minPence != null ? (
                <button
                    type="button"
                    className="manager-menu-margin-use-btn"
                    onClick={() => onApplyMinimum(minPence)}
                >
                    Use floor price (£{poundsStrFromPence(minPence)})
                </button>
            ) : null}
        </div>
    );
}

/**
 * Modal for managers to list, add, edit, and remove menu items (backend /menu-item).
 */
function ManagerMenuEditorModal({ isOpen, onClose, apiBaseUrl, onMenuChanged }) {
    const [items, setItems] = useState([]);
    const [categories, setCategories] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [editingId, setEditingId] = useState(null);
    const [form, setForm] = useState({
        name: '',
        description: '',
        pricePounds: '',
        calories: '',
        stock: '',
        costPounds: '',
        categoryId: '',
    });
    const [saving, setSaving] = useState(false);

    const marginFallbackCostPence = useMemo(() => {
        const trimmed = form.costPounds.trim();
        if (trimmed !== '') return null;
        if (editingId != null) {
            return items.find((i) => i.id === editingId)?.costToCreate ?? null;
        }
        const pp = penceFromPoundsInput(form.pricePounds);
        if (pp == null) return null;
        return Math.max(1, Math.round(pp * 0.5));
    }, [form.costPounds, form.pricePounds, editingId, items]);

    const authHeaders = useCallback(() => {
        const token = localStorage.getItem('managerToken');
        if (!token) throw new Error('Not signed in.');
        return {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${token}`,
        };
    }, []);

    const loadData = useCallback(async () => {
        setError('');
        setLoading(true);
        try {
            const [menuRes, catRes] = await Promise.all([
                fetch(`${apiBaseUrl}/menu-item`, { cache: 'no-store' }),
                fetch(`${apiBaseUrl}/menu-category`, { cache: 'no-store' }),
            ]);
            if (!menuRes.ok) {
                setError('Could not load menu items.');
                setItems([]);
            } else {
                const data = await menuRes.json();
                setItems(Array.isArray(data) ? data : []);
            }
            if (catRes.ok) {
                const c = await catRes.json();
                setCategories(Array.isArray(c) ? c : []);
            } else {
                setCategories([]);
            }
        } catch {
            setError('Could not connect to the server.');
            setItems([]);
        } finally {
            setLoading(false);
        }
    }, [apiBaseUrl]);

    useEffect(() => {
        if (isOpen) {
            loadData();
            setEditingId(null);
            setForm({
                name: '',
                description: '',
                pricePounds: '',
                calories: '',
                stock: '',
                costPounds: '',
                categoryId: '',
            });
        }
    }, [isOpen, loadData]);

    const sortedItems = [...items].sort((a, b) => {
        const ca = a.menuCategory?.name || '';
        const cb = b.menuCategory?.name || '';
        if (ca !== cb) return ca.localeCompare(cb);
        return String(a.name || '').localeCompare(String(b.name || ''));
    });

    const startEdit = (item) => {
        setEditingId(item.id);
        setForm({
            name: item.name || '',
            description: item.description || '',
            pricePounds: poundsStrFromPence(item.price),
            calories: item.calories != null ? String(item.calories) : '',
            stock: item.stock != null ? String(item.stock) : '',
            costPounds: poundsStrFromPence(item.costToCreate),
            categoryId: item.menuCategory?.id != null ? String(item.menuCategory.id) : '',
        });
    };

    const cancelEdit = () => {
        setEditingId(null);
        setForm({
            name: '',
            description: '',
            pricePounds: '',
            calories: '',
            stock: '',
            costPounds: '',
            categoryId: '',
        });
    };

    const handleSaveEdit = async (e) => {
        e.preventDefault();
        if (editingId == null) return;
        const price = penceFromPoundsInput(form.pricePounds);
        const costFromForm =
            form.costPounds.trim() === '' ? null : penceFromPoundsInput(form.costPounds);
        const editingRow = items.find((i) => i.id === editingId);
        if (price == null) {
            setError('Enter a valid price in pounds.');
            return;
        }
        const effectiveCost = costFromForm != null ? costFromForm : editingRow?.costToCreate ?? null;
        const minP = minPricePenceForSixtyPercentMargin(effectiveCost);
        if (minP != null && price < minP) {
            setError(
                `Price must be at least £${poundsStrFromPence(minP)} to keep a 60% gross margin on selling price (cost £${poundsStrFromPence(effectiveCost)}).`,
            );
            return;
        }
        setSaving(true);
        setError('');
        try {
            const headers = authHeaders();
            const body = {
                name: form.name.trim(),
                description: form.description.trim(),
                price,
                calories: form.calories === '' ? null : Number(form.calories),
                stock: form.stock === '' ? 0 : Number(form.stock),
            };
            if (costFromForm != null) body.costToCreate = costFromForm;

            const res = await fetch(`${apiBaseUrl}/menu-item/${editingId}`, {
                method: 'PUT',
                headers,
                body: JSON.stringify(body),
            });
            if (!res.ok) {
                const t = await res.text().catch(() => '');
                setError(t || 'Update failed.');
                setSaving(false);
                return;
            }

            const oldCatId = editingRow?.menuCategory?.id ?? null;
            const newCatId = form.categoryId === '' ? null : Number(form.categoryId);
            const authOnly = { Authorization: authHeaders().Authorization };

            if (oldCatId !== newCatId) {
                if (oldCatId != null) {
                    await fetch(
                        `${apiBaseUrl}/menu-item/${editingId}/menu-category/${oldCatId}`,
                        { method: 'DELETE', headers: authOnly },
                    ).catch(() => {});
                }
                if (newCatId != null) {
                    const catRes = await fetch(
                        `${apiBaseUrl}/menu-item/${editingId}/menu-category/${newCatId}`,
                        { method: 'POST', headers: authOnly },
                    );
                    if (!catRes.ok) {
                        setError('Item saved but category could not be updated.');
                    }
                }
            }

            await loadData();
            cancelEdit();
            if (onMenuChanged) onMenuChanged();
        } catch (err) {
            setError(err.message || 'Save failed.');
        } finally {
            setSaving(false);
        }
    };

    const handleCreate = async (e) => {
        e.preventDefault();
        const price = penceFromPoundsInput(form.pricePounds);
        const cost =
            form.costPounds.trim() === ''
                ? Math.max(1, Math.round(price * 0.5))
                : penceFromPoundsInput(form.costPounds);
        if (!form.name.trim()) {
            setError('Name is required.');
            return;
        }
        if (price == null) {
            setError('Enter a valid price in pounds.');
            return;
        }
        if (cost == null) {
            setError('Enter a valid cost in pounds (or leave blank for an estimate).');
            return;
        }
        const minCreate = minPricePenceForSixtyPercentMargin(cost);
        if (minCreate != null && price < minCreate) {
            setError(
                `Price must be at least £${poundsStrFromPence(minCreate)} to keep a 60% gross margin on selling price (cost £${poundsStrFromPence(cost)}).`,
            );
            return;
        }
        setSaving(true);
        setError('');
        try {
            const headers = authHeaders();
            const body = {
                name: form.name.trim(),
                description: form.description.trim(),
                price,
                costToCreate: cost,
                calories: form.calories === '' ? 0 : Number(form.calories),
                stock: form.stock === '' ? 0 : Number(form.stock),
            };
            const res = await fetch(`${apiBaseUrl}/menu-item`, {
                method: 'POST',
                headers,
                body: JSON.stringify(body),
            });
            if (!res.ok) {
                const t = await res.text().catch(() => '');
                setError(t || 'Could not create item.');
                setSaving(false);
                return;
            }
            const dto = await res.json();
            const newId = dto.id;
            const catId = form.categoryId === '' ? null : Number(form.categoryId);
            if (newId != null && catId != null) {
                await fetch(`${apiBaseUrl}/menu-item/${newId}/menu-category/${catId}`, {
                    method: 'POST',
                    headers: authHeaders(),
                });
            }
            await loadData();
            cancelEdit();
            if (onMenuChanged) onMenuChanged();
        } catch (err) {
            setError(err.message || 'Create failed.');
        } finally {
            setSaving(false);
        }
    };

    const handleDelete = async (item) => {
        if (!window.confirm(`Remove “${item.name}” from the menu?`)) return;
        setError('');
        try {
            const res = await fetch(`${apiBaseUrl}/menu-item/${item.id}`, {
                method: 'DELETE',
                headers: authHeaders(),
            });
            if (!res.ok && res.status !== 204) {
                setError('Could not delete item.');
                return;
            }
            if (editingId === item.id) cancelEdit();
            await loadData();
            if (onMenuChanged) onMenuChanged();
        } catch {
            setError('Delete failed.');
        }
    };

    if (!isOpen) return null;

    return (
        <div className="manager-menu-modal-overlay" onClick={onClose} role="presentation">
            <div
                className="manager-menu-modal-container"
                onClick={(ev) => ev.stopPropagation()}
                role="dialog"
                aria-labelledby="manager-menu-editor-title"
            >
                <header className="manager-account-modal-header">
                    <h2 id="manager-menu-editor-title" className="manager-account-modal-title">
                        Edit menu
                    </h2>
                    <button
                        type="button"
                        className="manager-account-modal-close-btn"
                        onClick={onClose}
                        aria-label="Close"
                    >
                        ×
                    </button>
                </header>

                <div className="manager-menu-modal-body">
                    <p className="manager-menu-modal-hint">
                        Prices and costs are in pounds (stored as pence).                         The editor shows a 60% gross-margin floor on selling price from cost. Changes apply to the live
                        menu for customers and staff.
                    </p>

                    {error ? <p className="manager-account-modal-error" role="alert">{error}</p> : null}

                    {editingId != null ? (
                        <form className="manager-menu-form" onSubmit={handleSaveEdit}>
                            <h3 className="manager-menu-form-title">Edit item</h3>
                            <div className="manager-account-form-group">
                                <label htmlFor="menu-edit-name">Name</label>
                                <input
                                    id="menu-edit-name"
                                    value={form.name}
                                    onChange={(ev) => setForm((p) => ({ ...p, name: ev.target.value }))}
                                    required
                                />
                            </div>
                            <div className="manager-account-form-group">
                                <label htmlFor="menu-edit-desc">Description</label>
                                <input
                                    id="menu-edit-desc"
                                    value={form.description}
                                    onChange={(ev) => setForm((p) => ({ ...p, description: ev.target.value }))}
                                />
                            </div>
                            <div className="manager-menu-form-row">
                                <div className="manager-account-form-group">
                                    <label htmlFor="menu-edit-price">Price (£)</label>
                                    <input
                                        id="menu-edit-price"
                                        type="text"
                                        inputMode="decimal"
                                        value={form.pricePounds}
                                        onChange={(ev) => setForm((p) => ({ ...p, pricePounds: ev.target.value }))}
                                        required
                                    />
                                </div>
                                <div className="manager-account-form-group">
                                    <label htmlFor="menu-edit-cost">Cost to create (£)</label>
                                    <input
                                        id="menu-edit-cost"
                                        type="text"
                                        inputMode="decimal"
                                        value={form.costPounds}
                                        onChange={(ev) => setForm((p) => ({ ...p, costPounds: ev.target.value }))}
                                    />
                                </div>
                            </div>
                            <MenuItemMarginPanel
                                pricePounds={form.pricePounds}
                                costPounds={form.costPounds}
                                fallbackCostPence={marginFallbackCostPence}
                                onApplyMinimum={(minPence) =>
                                    setForm((p) => ({ ...p, pricePounds: poundsStrFromPence(minPence) }))
                                }
                            />
                            <div className="manager-menu-form-row">
                                <div className="manager-account-form-group">
                                    <label htmlFor="menu-edit-cal">Calories</label>
                                    <input
                                        id="menu-edit-cal"
                                        type="number"
                                        min="0"
                                        value={form.calories}
                                        onChange={(ev) => setForm((p) => ({ ...p, calories: ev.target.value }))}
                                    />
                                </div>
                                <div className="manager-account-form-group">
                                    <label htmlFor="menu-edit-stock">Stock</label>
                                    <input
                                        id="menu-edit-stock"
                                        type="number"
                                        min="0"
                                        value={form.stock}
                                        onChange={(ev) => setForm((p) => ({ ...p, stock: ev.target.value }))}
                                    />
                                </div>
                            </div>
                            <div className="manager-account-form-group">
                                <label htmlFor="menu-edit-cat">Category</label>
                                <select
                                    id="menu-edit-cat"
                                    value={form.categoryId}
                                    onChange={(ev) => setForm((p) => ({ ...p, categoryId: ev.target.value }))}
                                >
                                    <option value="">— None —</option>
                                    {categories.map((c) => (
                                        <option key={c.id} value={String(c.id)}>
                                            {c.name}
                                        </option>
                                    ))}
                                </select>
                            </div>
                            <div className="manager-account-modal-actions">
                                <button type="submit" className="manager-account-btn-primary" disabled={saving}>
                                    {saving ? 'Saving…' : 'Save changes'}
                                </button>
                                <button type="button" className="manager-account-btn-secondary" onClick={cancelEdit}>
                                    Cancel
                                </button>
                            </div>
                        </form>
                    ) : (
                        <form className="manager-menu-form manager-menu-form--new" onSubmit={handleCreate}>
                            <h3 className="manager-menu-form-title">Add menu item</h3>
                            <div className="manager-account-form-group">
                                <label htmlFor="menu-new-name">Name</label>
                                <input
                                    id="menu-new-name"
                                    value={form.name}
                                    onChange={(ev) => setForm((p) => ({ ...p, name: ev.target.value }))}
                                    required
                                />
                            </div>
                            <div className="manager-account-form-group">
                                <label htmlFor="menu-new-desc">Description</label>
                                <input
                                    id="menu-new-desc"
                                    value={form.description}
                                    onChange={(ev) => setForm((p) => ({ ...p, description: ev.target.value }))}
                                />
                            </div>
                            <div className="manager-menu-form-row">
                                <div className="manager-account-form-group">
                                    <label htmlFor="menu-new-price">Price (£)</label>
                                    <input
                                        id="menu-new-price"
                                        type="text"
                                        inputMode="decimal"
                                        placeholder="e.g. 12.00"
                                        value={form.pricePounds}
                                        onChange={(ev) => setForm((p) => ({ ...p, pricePounds: ev.target.value }))}
                                        required
                                    />
                                </div>
                                <div className="manager-account-form-group">
                                    <label htmlFor="menu-new-cost">Cost (£)</label>
                                    <input
                                        id="menu-new-cost"
                                        type="text"
                                        inputMode="decimal"
                                        placeholder="optional"
                                        value={form.costPounds}
                                        onChange={(ev) => setForm((p) => ({ ...p, costPounds: ev.target.value }))}
                                    />
                                </div>
                            </div>
                            <MenuItemMarginPanel
                                pricePounds={form.pricePounds}
                                costPounds={form.costPounds}
                                fallbackCostPence={marginFallbackCostPence}
                                onApplyMinimum={(minPence) =>
                                    setForm((p) => ({ ...p, pricePounds: poundsStrFromPence(minPence) }))
                                }
                            />
                            <div className="manager-menu-form-row">
                                <div className="manager-account-form-group">
                                    <label htmlFor="menu-new-cal">Calories</label>
                                    <input
                                        id="menu-new-cal"
                                        type="number"
                                        min="0"
                                        value={form.calories}
                                        onChange={(ev) => setForm((p) => ({ ...p, calories: ev.target.value }))}
                                    />
                                </div>
                                <div className="manager-account-form-group">
                                    <label htmlFor="menu-new-stock">Stock</label>
                                    <input
                                        id="menu-new-stock"
                                        type="number"
                                        min="0"
                                        value={form.stock}
                                        onChange={(ev) => setForm((p) => ({ ...p, stock: ev.target.value }))}
                                    />
                                </div>
                            </div>
                            <div className="manager-account-form-group">
                                <label htmlFor="menu-new-cat">Category</label>
                                <select
                                    id="menu-new-cat"
                                    value={form.categoryId}
                                    onChange={(ev) => setForm((p) => ({ ...p, categoryId: ev.target.value }))}
                                >
                                    <option value="">— None —</option>
                                    {categories.map((c) => (
                                        <option key={c.id} value={String(c.id)}>
                                            {c.name}
                                        </option>
                                    ))}
                                </select>
                            </div>
                            <div className="manager-account-modal-actions">
                                <button type="submit" className="manager-account-btn-primary" disabled={saving}>
                                    {saving ? 'Adding…' : 'Add item'}
                                </button>
                            </div>
                        </form>
                    )}

                    <div className="manager-menu-table-wrap">
                        {loading ? (
                            <p className="manager-menu-loading">Loading menu…</p>
                        ) : (
                            <table className="manager-menu-table">
                                <thead>
                                    <tr>
                                        <th>Item</th>
                                        <th>Category</th>
                                        <th>£</th>
                                        <th>Stock</th>
                                        <th />
                                    </tr>
                                </thead>
                                <tbody>
                                    {sortedItems.length === 0 ? (
                                        <tr>
                                            <td colSpan={5}>No menu items yet.</td>
                                        </tr>
                                    ) : null}
                                    {sortedItems.map((item) => (
                                        <tr key={item.id} className={editingId === item.id ? 'manager-menu-row-active' : ''}>
                                            <td>
                                                <span className="manager-menu-item-name">{item.name}</span>
                                                {item.description ? (
                                                    <span className="manager-menu-item-desc">{item.description}</span>
                                                ) : null}
                                            </td>
                                            <td>{item.menuCategory?.name || '—'}</td>
                                            <td>{poundsStrFromPence(item.price)}</td>
                                            <td>{item.stock ?? '—'}</td>
                                            <td className="manager-menu-actions">
                                                <button
                                                    type="button"
                                                    className="manager-menu-btn-edit"
                                                    onClick={() => startEdit(item)}
                                                    disabled={editingId != null && editingId !== item.id}
                                                >
                                                    Edit
                                                </button>
                                                <button
                                                    type="button"
                                                    className="manager-menu-btn-delete"
                                                    onClick={() => handleDelete(item)}
                                                    disabled={editingId != null}
                                                >
                                                    Delete
                                                </button>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        )}
                    </div>
                </div>
            </div>
        </div>
    );
}

export default ManagerMenuEditorModal;
