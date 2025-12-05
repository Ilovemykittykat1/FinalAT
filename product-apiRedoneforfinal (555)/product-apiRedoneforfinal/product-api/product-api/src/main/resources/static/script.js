const apiUrl = "/api/products";

// Load ALL products
async function loadProducts() {
    const res = await fetch(apiUrl);
    const products = await res.json();

    const table = document.querySelector("#productTable tbody");
    table.innerHTML = "";

    products.forEach(p => {
        const row = document.createElement("tr");
        row.innerHTML = `
            <td>${p.id}</td>
            <td>${p.name}</td>
            <td>$${p.price.toFixed(2)}</td>
            <td>${p.quantity}</td>
            <td>${p.restockLevel}</td>
            <td>${p.category || "-"}</td>
            <td>
                <button class="action-btn" onclick="editProduct(${p.id}, '${p.name}', ${p.price}, ${p.quantity}, ${p.restockLevel}, '${p.category || ""}')">Edit</button>
                <button class="action-btn" onclick="deleteProduct(${p.id})">Delete</button>
                <button class="restock-btn" onclick="restockPrompt(${p.id})">Restock</button>
            </td>
        `;
        table.appendChild(row);
    });
}

// Add or Update product
document.getElementById("productForm").addEventListener("submit", async e => {
    e.preventDefault();

    const id = document.getElementById("productId").value;
    const product = {
        name: document.getElementById("name").value,
        price: parseFloat(document.getElementById("price").value),
        quantity: parseInt(document.getElementById("quantity").value),
        restockLevel: parseInt(document.getElementById("restockLevel").value),
        category: document.getElementById("category").value
    };

    const method = id ? "PUT" : "POST";
    const url = id ? `${apiUrl}/${id}` : apiUrl;

    await fetch(url, {
        method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(product)
    });

    e.target.reset();
    document.getElementById("saveBtn").textContent = "Add Product";
    document.getElementById("productId").value = "";

    loadProducts();
});

// Edit
function editProduct(id, name, price, quantity, restockLevel, category) {
    document.getElementById("productId").value = id;
    document.getElementById("name").value = name;
    document.getElementById("price").value = price;
    document.getElementById("quantity").value = quantity;
    document.getElementById("restockLevel").value = restockLevel;
    document.getElementById("category").value = category;
    document.getElementById("saveBtn").textContent = "Update Product";
}

// Delete
async function deleteProduct(id) {
    await fetch(`${apiUrl}/${id}`, { method: "DELETE" });
    loadProducts();
}

// Restock
function restockPrompt(id) {
    const amount = prompt("Enter restock amount:");
    if (amount && amount > 0) restockProduct(id, amount);
}

// Restock action
async function restockProduct(id, amount) {
    await fetch(`/api/products/restock/${id}?amount=${amount}`, { method: "POST" });
    loadProducts();
    loadLogs();
}

// Low stock
async function loadLowStock() {
    const res = await fetch("/api/products/low-stock");
    const data = await res.json();

    const list = document.getElementById("lowStockList");
    list.innerHTML = "";

    data.forEach(item => {
        list.innerHTML += `<li>${item.name} — Only ${item.quantity} left!</li>`;
    });
}

// Logs
async function loadLogs() {
    const res = await fetch("/api/products/logs");
    const logs = await res.json();

    const list = document.getElementById("restockLogs");
    list.innerHTML = "";

    logs.forEach(log => {
        list.innerHTML += `<li>${log.time}: ${log.message}</li>`;
    });
}

// Alerts
async function loadAlerts() {
    const res = await fetch("/api/products/alerts");
    const alerts = await res.json();

    const list = document.getElementById("alertEvents");
    list.innerHTML = "";

    alerts.forEach(alert => {
        list.innerHTML += `<li>${alert.time}: ${alert.alertMessage}</li>`;
    });
}

loadProducts();
loadLogs();
loadAlerts();
