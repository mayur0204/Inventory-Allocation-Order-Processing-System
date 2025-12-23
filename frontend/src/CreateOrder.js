import React, { useState, useEffect } from 'react';

const CreateOrder = () => {
    const [products, setProducts] = useState([]);
    const [cart, setCart] = useState({});
    const [loading, setLoading] = useState(false);
    const [message, setMessage] = useState("");

    useEffect(() => {
        fetch('http://localhost:8080/products')
            .then(res => res.json())
            .then(data => setProducts(data))
            .catch(err => console.error("Error loading products:", err));
    }, []);

    const handleQtyChange = (pid, qty) => {
        setCart({ ...cart, [pid]: qty });
    };

    const submitOrder = async () => {
        setLoading(true);
        setMessage("");

        const items = Object.keys(cart).map(pid => ({
            productId: pid,
            requestedQty: parseInt(cart[pid])
        })).filter(item => item.requestedQty > 0);

        if (items.length === 0) {
            setMessage("Please select at least one item.");
            setLoading(false);
            return;
        }

        // Hardcoded Customer ID 1 for this task context
        const payload = { customerId: 1, items: items };

        try {
            const res = await fetch('http://localhost:8080/orders', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            
            if (!res.ok) {
                const errData = await res.json(); 
                throw new Error(errData.message || "Server Error");
            }

            const data = await res.json();
            
            if(data.status === "PARTIAL") setMessage("Order Partial! Some items missing.");
            else if(data.status === "REJECTED") setMessage("Order Rejected! Out of Stock.");
            else setMessage("Order Success!");
            
            // Refresh stock
            fetch('http://localhost:8080/products')
                .then(res => res.json())
                .then(data => setProducts(data));

        } catch (err) {
            setMessage("Error: " + err.message);
        }
        setLoading(false);
    };

    return (
        <div style={{ padding: '20px', fontFamily: 'Arial', maxWidth: '600px', margin: '0 auto' }}>
            <h2 style={{ borderBottom: '2px solid #333', paddingBottom: '10px' }}>Create Order</h2>
            
            {products.length === 0 ? <p>Loading products...</p> : null}
            
            {products.map(p => (
                <div key={p.productId} style={{ 
                    border: '1px solid #ddd', 
                    borderRadius: '8px',
                    padding: '15px', 
                    marginBottom: '10px',
                    display: 'flex', 
                    justifyContent: 'space-between',
                    alignItems: 'center',
                    backgroundColor: '#f9f9f9'
                }}>
                    <div>
                        <strong style={{ fontSize: '1.1em' }}>{p.name}</strong> <br/>
                        <span style={{ color: '#555' }}>${p.price}</span> | 
                        <span style={{ color: p.availableQuantity < 5 ? 'red' : 'green', fontWeight: 'bold' }}> Stock: {p.availableQuantity}</span>
                    </div>
                    <div style={{ display: 'flex', alignItems: 'center' }}>
                        <label style={{ marginRight: '10px', fontSize: '0.9em' }}>Qty:</label>
                        <input 
                            type="number" 
                            min="0"
                            style={{ width: '60px', padding: '5px' }}
                            onChange={(e) => handleQtyChange(p.productId, e.target.value)}
                        />
                    </div>
                </div>
            ))}
            
            <button 
                onClick={submitOrder} 
                disabled={loading} 
                style={{ 
                    marginTop: '20px',
                    padding: '12px 25px', 
                    backgroundColor: '#007bff', 
                    color: 'white', 
                    border: 'none', 
                    borderRadius: '5px',
                    cursor: loading ? 'not-allowed' : 'pointer',
                    fontSize: '1em',
                    opacity: loading ? 0.7 : 1
                }}>
                {loading ? "Processing..." : "Place Order"}
            </button>
            
            {message && <div style={{ 
                marginTop: '20px', 
                padding: '15px', 
                backgroundColor: message.includes('Success') ? '#d4edda' : '#f8d7da',
                color: message.includes('Success') ? '#155724' : '#721c24',
                borderRadius: '5px',
                fontWeight: 'bold'
            }}>
                {message}
            </div>}
        </div>
    );
};

export default CreateOrder;
