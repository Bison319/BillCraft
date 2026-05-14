// BillCraft Frontend Application
const API = '/api/v1';
let token = null;
let products = [];
let allCustomers = [];
let allProducts = [];

function debounce(fn, ms) { let t; return (...a) => { clearTimeout(t); t = setTimeout(() => fn(...a), ms); }; }

// Auth
document.getElementById('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const username = document.getElementById('loginUsername').value;
    const password = document.getElementById('loginPassword').value;
    try {
        const res = await fetch(`${API}/auth/login`, {
            method: 'POST', headers: {'Content-Type':'application/json'},
            body: JSON.stringify({username, password})
        });
        if (!res.ok) throw new Error('Login failed');
        const data = await res.json();
        token = data.accessToken;
        document.getElementById('currentUser').textContent = data.username;
        document.getElementById('loginPage').classList.remove('active');
        document.getElementById('mainApp').classList.add('active');
        loadDashboard();
    } catch(err) { alert('Login failed: ' + err.message); }
});

document.getElementById('logoutBtn').addEventListener('click', () => {
    token = null;
    document.getElementById('mainApp').classList.remove('active');
    document.getElementById('loginPage').classList.add('active');
    // Reset nav to dashboard so next login starts fresh
    document.querySelectorAll('.nav-item').forEach(i => i.classList.remove('active'));
    document.querySelector('.nav-item[data-page="dashboard"]').classList.add('active');
    document.querySelectorAll('.content-page').forEach(p => p.classList.remove('active'));
    document.getElementById('dashboardPage').classList.add('active');
    document.getElementById('pageTitle').textContent = 'Dashboard';
});

// Navigation
document.querySelectorAll('.nav-item').forEach(item => {
    item.addEventListener('click', () => {
        document.querySelectorAll('.nav-item').forEach(i => i.classList.remove('active'));
        item.classList.add('active');
        const page = item.dataset.page;
        document.querySelectorAll('.content-page').forEach(p => p.classList.remove('active'));
        document.getElementById(page + 'Page').classList.add('active');
        document.getElementById('pageTitle').textContent = item.textContent.trim();
        loadPageData(page);
    });
});

function loadPageData(page) {
    switch(page) {
        case 'dashboard': loadDashboard(); break;
        case 'customers': loadCustomers(); break;
        case 'products': loadProducts(); break;
        case 'invoices': loadInvoices(); break;
        case 'payments': loadPayments(); break;
    }
}

function api(url, options = {}) {
    options.headers = { ...options.headers, 'Content-Type':'application/json', 'Authorization': `Bearer ${token}` };
    return fetch(url, options);
}

// Dashboard
async function loadDashboard() {
    try {
        const res = await api(`${API}/reports/dashboard`);
        const data = await res.json();
        document.getElementById('statTotalSales').textContent = '₹' + formatNum(data.totalSales);
        document.getElementById('statPending').textContent = '₹' + formatNum(data.pendingPayments);
        document.getElementById('statGst').textContent = '₹' + formatNum(data.gstCollected);
        document.getElementById('statInvoices').textContent = data.totalInvoices;
    } catch(e) {}
    try {
        const res = await api(`${API}/invoices/pending-dues`);
        const dues = await res.json();
        const tbody = document.getElementById('pendingDuesTable');
        tbody.innerHTML = dues.slice(0, 10).map(inv => `<tr>
            <td>${inv.invoiceNumber}</td>
            <td>${inv.customer?.customerName || '-'}</td>
            <td>₹${formatNum(inv.totalAmount)}</td>
            <td>₹${formatNum(inv.pendingAmount)}</td>
            <td>${inv.dueDate || '-'}</td>
            <td>${statusBadge(inv.invoiceStatus)}</td>
        </tr>`).join('');
    } catch(e) {}
}

// Customers
async function loadCustomers() {
    const search = document.getElementById('customerSearch').value;
    const res = await api(`${API}/customers?name=${search}&size=50`);
    const data = await res.json();
    const tbody = document.getElementById('customersTable');
    tbody.innerHTML = (data.content || []).map(c => `<tr>
        <td>${c.customerName}</td><td>${c.mobileNumber}</td><td>${c.email || '-'}</td><td>${c.gstNumber || '-'}</td>
        <td><button class="btn btn-sm btn-primary" onclick="editCustomer(${c.id})">Edit</button>
        <button class="btn btn-sm btn-danger" onclick="deleteCustomer(${c.id})">Del</button></td>
    </tr>`).join('');
}
document.getElementById('customerSearch').addEventListener('input', debounce(loadCustomers, 300));

function showCustomerForm(customer = null) {
    document.getElementById('modalTitle').textContent = customer ? 'Edit Customer' : 'Add Customer';
    document.getElementById('modalBody').innerHTML = `
        <form id="customerForm">
            <div class="form-group"><label>Name *</label><input id="cf_name" value="${customer?.customerName||''}" required></div>
            <div class="form-row">
                <div class="form-group"><label>Mobile *</label><input id="cf_mobile" value="${customer?.mobileNumber||''}" required></div>
                <div class="form-group"><label>Email</label><input id="cf_email" value="${customer?.email||''}"></div>
            </div>
            <div class="form-group"><label>Address</label><textarea id="cf_address">${customer?.address||''}</textarea></div>
            <div class="form-group"><label>GST Number</label><input id="cf_gst" value="${customer?.gstNumber||''}"></div>
            <button type="submit" class="btn btn-primary">${customer ? 'Update' : 'Create'}</button>
        </form>`;
    document.getElementById('customerForm').onsubmit = async (e) => {
        e.preventDefault();
        const body = { customerName: gv('cf_name'), mobileNumber: gv('cf_mobile'), email: gv('cf_email'), address: gv('cf_address'), gstNumber: gv('cf_gst') };
        const url = customer ? `${API}/customers/${customer.id}` : `${API}/customers`;
        await api(url, { method: customer ? 'PUT' : 'POST', body: JSON.stringify(body) });
        closeModal(); loadCustomers();
    };
    openModal();
}

async function editCustomer(id) {
    const res = await api(`${API}/customers/${id}`);
    const c = await res.json();
    showCustomerForm(c);
}

async function deleteCustomer(id) {
    if (!confirm('Delete this customer?')) return;
    await api(`${API}/customers/${id}`, {method:'DELETE'});
    loadCustomers();
}

// Products
async function loadProducts() {
    const search = document.getElementById('productSearch').value;
    const res = await api(`${API}/products?name=${search}&size=50`);
    const data = await res.json();
    products = data.content || [];
    const tbody = document.getElementById('productsTable');
    tbody.innerHTML = products.map(p => `<tr>
        <td>${p.productName}</td><td>${p.category}</td><td>₹${formatNum(p.unitPrice)}</td>
        <td>${p.gstPercentage}%</td><td>${p.stockQuantity}</td>
        <td><button class="btn btn-sm btn-primary" onclick="editProduct(${p.id})">Edit</button></td>
    </tr>`).join('');
}
document.getElementById('productSearch').addEventListener('input', debounce(loadProducts, 300));

function showProductForm(product = null) {
    document.getElementById('modalTitle').textContent = product ? 'Edit Product' : 'Add Product';
    document.getElementById('modalBody').innerHTML = `
        <form id="productForm">
            <div class="form-group"><label>Product Name *</label><input id="pf_name" value="${product?.productName||''}" required></div>
            <div class="form-row">
                <div class="form-group"><label>Category *</label><input id="pf_cat" value="${product?.category||''}" required></div>
                <div class="form-group"><label>Stock Qty *</label><input type="number" id="pf_stock" value="${product?.stockQuantity||0}" required></div>
            </div>
            <div class="form-row">
                <div class="form-group"><label>Unit Price *</label><input type="number" step="0.01" id="pf_price" value="${product?.unitPrice||''}" required></div>
                <div class="form-group"><label>GST % *</label><input type="number" step="0.01" id="pf_gst" value="${product?.gstPercentage||18}" required></div>
            </div>
            <button type="submit" class="btn btn-primary">${product ? 'Update' : 'Create'}</button>
        </form>`;
    document.getElementById('productForm').onsubmit = async (e) => {
        e.preventDefault();
        const body = { productName: gv('pf_name'), category: gv('pf_cat'), unitPrice: parseFloat(gv('pf_price')), gstPercentage: parseFloat(gv('pf_gst')), stockQuantity: parseInt(gv('pf_stock')) };
        const url = product ? `${API}/products/${product.id}` : `${API}/products`;
        await api(url, { method: product ? 'PUT' : 'POST', body: JSON.stringify(body) });
        closeModal(); loadProducts();
    };
    openModal();
}

async function editProduct(id) {
    const res = await api(`${API}/products/${id}`);
    const p = await res.json();
    showProductForm(p);
}

// Invoices
async function loadInvoices() {
    const status = document.getElementById('invoiceStatusFilter').value;
    const custSearch = (document.getElementById('invSearchCustomer').value || '').trim().toLowerCase();
    const month = document.getElementById('invSearchMonth').value;
    const fromDate = document.getElementById('invSearchFrom').value;
    const toDate = document.getElementById('invSearchTo').value;

    let params = 'size=200&sort=createdAt,desc';
    if (status) params += '&status=' + status;
    if (fromDate) params += '&startDate=' + fromDate + 'T00:00:00';
    if (toDate) params += '&endDate=' + toDate + 'T23:59:59';

    const res = await api(`${API}/invoices?${params}`);
    const data = await res.json();
    let rows = data.content || [];

    // Client-side filters: customer name and month
    if (custSearch) {
        rows = rows.filter(inv => (inv.customer?.customerName || '').toLowerCase().includes(custSearch));
    }
    if (month) {
        const m = parseInt(month);
        rows = rows.filter(inv => inv.createdAt && new Date(inv.createdAt).getMonth() + 1 === m);
    }

    // Summary
    const totalAmt = rows.reduce((s,i) => s + (i.totalAmount||0), 0);
    const totalPaid = rows.reduce((s,i) => s + (i.paidAmount||0), 0);
    const totalPending = rows.reduce((s,i) => s + (i.pendingAmount||0), 0);
    document.getElementById('invoiceResultSummary').innerHTML = rows.length
        ? `Showing <strong>${rows.length}</strong> invoice(s) — Total: <strong>₹${formatNum(totalAmt)}</strong> | Paid: <strong style="color:green">₹${formatNum(totalPaid)}</strong> | Pending: <strong style="color:#e65100">₹${formatNum(totalPending)}</strong>`
        : '<em>No invoices found</em>';

    const tbody = document.getElementById('invoicesTable');
    tbody.innerHTML = rows.map(inv => `<tr>
        <td>${inv.invoiceNumber}</td>
        <td><a href="#" onclick="showCustomerInvoices(${inv.customer?.id}, '${esc(inv.customer?.customerName)}');return false;" style="color:#2d5016;text-decoration:underline;cursor:pointer">${inv.customer?.customerName || '-'}</a></td>
        <td>${formatDate(inv.createdAt)}</td>
        <td>₹${formatNum(inv.totalAmount)}</td><td>₹${formatNum(inv.paidAmount)}</td>
        <td>₹${formatNum(inv.pendingAmount)}</td><td>${statusBadge(inv.invoiceStatus)}</td>
        <td>
            <button class="btn btn-sm btn-success" onclick="showPaymentFormForInvoice(${inv.id}, ${inv.customer?.id}, '${inv.invoiceNumber}')">Pay</button>
            <button class="btn btn-sm" style="background:#2d5016;color:#fff;margin-left:4px" onclick="downloadInvoice(${inv.id})">📄</button>
        </td>
    </tr>`).join('');
}

function clearInvoiceFilters() {
    document.getElementById('invSearchCustomer').value = '';
    document.getElementById('invoiceStatusFilter').value = '';
    document.getElementById('invSearchMonth').value = '';
    document.getElementById('invSearchFrom').value = '';
    document.getElementById('invSearchTo').value = '';
    loadInvoices();
}
document.getElementById('invoiceStatusFilter').addEventListener('change', loadInvoices);
document.getElementById('invSearchMonth').addEventListener('change', loadInvoices);
document.getElementById('invSearchCustomer').addEventListener('input', debounce(loadInvoices, 300));

function downloadInvoice(id) {
    window.open(`${API}/invoices/${id}/download?token=${token}`, '_blank');
}

function esc(s) { return (s||'').replace(/'/g, "\\'"); }

async function showCustomerInvoices(custId, custName) {
    document.getElementById('modalTitle').textContent = 'Invoices — ' + custName;
    document.getElementById('modalBody').innerHTML = `
        <div style="margin-bottom:15px">
            <div class="form-row">
                <div class="form-group"><label>From Date</label><input type="date" id="cif_start"></div>
                <div class="form-group"><label>To Date</label><input type="date" id="cif_end"></div>
                <div class="form-group"><label>Min Amount</label><input type="number" id="cif_min" placeholder="0"></div>
                <div class="form-group"><label>Max Amount</label><input type="number" id="cif_max" placeholder="Any"></div>
                <div class="form-group"><label>Status</label>
                    <select id="cif_status"><option value="">All</option><option>DRAFT</option><option>PARTIALLY_PAID</option><option>PAID</option><option>OVERDUE</option></select>
                </div>
            </div>
            <button class="btn btn-primary btn-sm" onclick="filterCustomerInvoices(${custId}, '${esc(custName)}')">Filter</button>
            <button class="btn btn-sm" style="background:#2d5016;color:#fff;margin-left:6px" onclick="downloadCustomerInvoices(${custId})">📄 Download All</button>
        </div>
        <div id="custInvSummary"></div>
        <div id="custInvPaymentSplit"></div>
        <div id="custInvTable"></div>`;
    openModal();
    filterCustomerInvoices(custId, custName);
}

async function filterCustomerInvoices(custId, custName) {
    let params = '';
    const s = document.getElementById('cif_start').value;
    const e = document.getElementById('cif_end').value;
    const mn = document.getElementById('cif_min').value;
    const mx = document.getElementById('cif_max').value;
    const st = document.getElementById('cif_status').value;
    if (s) params += '&startDate=' + s;
    if (e) params += '&endDate=' + e;
    if (mn) params += '&minAmount=' + mn;
    if (mx) params += '&maxAmount=' + mx;
    if (st) params += '&status=' + st;

    const res = await api(`${API}/invoices/customer/${custId}/filter?x=1${params}`);
    const data = await res.json();

    document.getElementById('custInvSummary').innerHTML = `
        <div style="display:grid;grid-template-columns:repeat(4,1fr);gap:10px;margin-bottom:15px">
            <div style="background:#f0f9eb;padding:12px;border-radius:8px;text-align:center"><small>Invoices</small><br><strong>${data.totalInvoices}</strong></div>
            <div style="background:#f0f9eb;padding:12px;border-radius:8px;text-align:center"><small>Total</small><br><strong>₹${formatNum(data.totalAmount)}</strong></div>
            <div style="background:#e8f5e9;padding:12px;border-radius:8px;text-align:center"><small>Paid</small><br><strong style="color:green">₹${formatNum(data.totalPaid)}</strong></div>
            <div style="background:#fff3e0;padding:12px;border-radius:8px;text-align:center"><small>Pending</small><br><strong style="color:#e65100">₹${formatNum(data.totalPending)}</strong></div>
        </div>`;

    const split = data.paymentSplit || {};
    const splitHtml = Object.keys(split).length ? Object.entries(split).map(([k,v]) =>
        `<span style="display:inline-block;background:#f0f9eb;padding:6px 14px;border-radius:6px;margin:3px;border-left:4px solid #2d5016"><small>${k}</small><br><strong>₹${formatNum(v)}</strong></span>`
    ).join('') : '<em>No payments yet</em>';
    document.getElementById('custInvPaymentSplit').innerHTML = `<div style="margin-bottom:15px"><strong>Payment Split:</strong> <span style="margin-left:4px;color:#666">(${data.totalPayments} transactions)</span><br>${splitHtml}</div>`;

    document.getElementById('custInvTable').innerHTML = `
        <table class="table"><thead><tr><th>Invoice #</th><th>Date</th><th>Amount</th><th>Paid</th><th>Pending</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>${(data.invoices || []).map(inv => `<tr>
            <td>${inv.invoiceNumber}</td><td>${formatDate(inv.createdAt)}</td>
            <td>₹${formatNum(inv.totalAmount)}</td><td>₹${formatNum(inv.paidAmount)}</td>
            <td>₹${formatNum(inv.pendingAmount)}</td><td>${statusBadge(inv.invoiceStatus)}</td>
            <td><button class="btn btn-sm" style="background:#2d5016;color:#fff" onclick="downloadInvoice(${inv.id})">📄</button></td>
        </tr>`).join('')}</tbody></table>`;
}

function downloadCustomerInvoices(custId) {
    let params = '';
    const s = document.getElementById('cif_start')?.value;
    const e = document.getElementById('cif_end')?.value;
    const mn = document.getElementById('cif_min')?.value;
    const mx = document.getElementById('cif_max')?.value;
    const st = document.getElementById('cif_status')?.value;
    if (s) params += '&startDate=' + s;
    if (e) params += '&endDate=' + e;
    if (mn) params += '&minAmount=' + mn;
    if (mx) params += '&maxAmount=' + mx;
    if (st) params += '&status=' + st;
    window.open(`${API}/invoices/customer/${custId}/download?token=${token}${params}`, '_blank');
}

let selectedCustomerId = null;

async function loadAllLookups() {
    try {
        const [cRes, pRes] = await Promise.all([api(`${API}/customers/all`), api(`${API}/products/all`)]);
        allCustomers = await cRes.json();
        allProducts = await pRes.json();
    } catch(e) {}
}

function showInvoiceForm() {
    selectedCustomerId = null;
    loadAllLookups().then(() => {
        document.getElementById('modalTitle').textContent = 'Create Invoice';
        document.getElementById('modalBody').innerHTML = `
            <div id="invoiceForm">
                <div class="form-group" style="position:relative">
                    <label>Customer *</label>
                    <input type="text" id="if_customer_search" placeholder="Type customer name..." autocomplete="off">
                    <input type="hidden" id="if_customer_id">
                    <div id="customerDropdown" class="autocomplete-dropdown"></div>
                </div>
                <div id="newCustomerPanel" style="display:none; background:#f8f9fa; padding:12px; border-radius:6px; margin-bottom:12px;">
                    <h5 style="margin-bottom:8px">New Customer Details</h5>
                    <div class="form-row">
                        <div class="form-group"><label>Mobile *</label><input id="nc_mobile" placeholder="Mobile number"></div>
                        <div class="form-group"><label>Email</label><input id="nc_email" placeholder="Email"></div>
                    </div>
                    <div class="form-row">
                        <div class="form-group"><label>Address</label><input id="nc_address" placeholder="Address"></div>
                        <div class="form-group"><label>GST Number</label><input id="nc_gst" placeholder="GST Number"></div>
                    </div>
                </div>
                <div class="form-row">
                    <div class="form-group"><label>Due Date</label><input type="date" id="if_due"></div>
                    <div class="form-group"><label>Notes</label><input id="if_notes" placeholder="Optional notes"></div>
                </div>
                <h4 style="margin:12px 0 8px">Items</h4>
                <div id="invoiceItems"></div>
                <button type="button" class="btn btn-sm btn-warning" onclick="addInvoiceItem()">+ Add Item</button>
                <hr style="margin:16px 0">
                <button type="button" class="btn btn-primary" onclick="submitInvoice()">Create Invoice</button>
            </div>`;

        setupCustomerAutocomplete();
        addInvoiceItem();
        openModal();
    });
}

async function submitInvoice() {
          try {
            // Validate customer
            const custName = document.getElementById('if_customer_search').value.trim();
            if (!custName) { alert('Please enter a customer name'); return; }

            // Validate at least one item has product and price
            const allItems = document.querySelectorAll('.inv-item');
            if (allItems.length === 0) { alert('Please add at least one item'); return; }
            for (const r of allItems) {
                const s = r.querySelector('.ii-product-select');
                if (!s.value || s.value === '') { alert('Please select a product for each item'); return; }
                if (!r.querySelector('.ii-price').value) { alert('Please enter a price for each item'); return; }
            }

            // If new customer, create first
            let custId = selectedCustomerId;
            if (!custId) {
                const mobile = document.getElementById('nc_mobile')?.value?.trim();
                if (!custName || !mobile) { alert('Please provide customer name and mobile number'); return; }
                try {
                    const cRes = await api(`${API}/customers`, { method: 'POST', body: JSON.stringify({
                        customerName: custName, mobileNumber: mobile,
                        email: document.getElementById('nc_email')?.value || '',
                        address: document.getElementById('nc_address')?.value || '',
                        gstNumber: document.getElementById('nc_gst')?.value || ''
                    })});
                    if (!cRes.ok) { const err = await cRes.json(); alert('Customer creation failed: ' + err.message); return; }
                    const newCust = await cRes.json();
                    custId = newCust.id;
                } catch(err) { alert('Failed to create customer'); return; }
            }

            // Collect items — create new products if needed
            const items = [];
            const itemRows = document.querySelectorAll('.inv-item');
            for (const row of itemRows) {
                const sel = row.querySelector('.ii-product-select');
                const selVal = sel.value;
                let productId = null;
                let productName = '';
                let unitPrice = parseFloat(row.querySelector('.ii-price').value);
                let gstPct = parseFloat(row.querySelector('.ii-gst').value);

                if (selVal === '__new__') {
                    const newName = row.querySelector('.ii-new-name').value.trim();
                    const newCat = row.querySelector('.ii-new-cat').value.trim() || 'General';
                    if (!newName) { alert('Please enter new product name'); return; }
                    try {
                        const pRes = await api(`${API}/products`, { method: 'POST', body: JSON.stringify({
                            productName: newName, category: newCat, unitPrice: unitPrice, gstPercentage: gstPct, stockQuantity: 100
                        })});
                        if (!pRes.ok) { const err = await pRes.json(); alert('Product creation failed: ' + err.message); return; }
                        const newProd = await pRes.json();
                        productId = newProd.id;
                        productName = newProd.productName;
                    } catch(err) { alert('Failed to create product'); return; }
                } else {
                    productId = parseInt(selVal);
                    const prod = allProducts.find(p => p.id === productId);
                    productName = prod ? prod.productName : '';
                }

                items.push({
                    productId, productName,
                    quantity: parseInt(row.querySelector('.ii-qty').value),
                    unitPrice, gstPercentage: gstPct
                });
            }

            const dueVal = document.getElementById('if_due').value;
            const body = { customerId: custId, dueDate: dueVal || null, notes: document.getElementById('if_notes').value || null, items };
            const res = await api(`${API}/invoices`, { method: 'POST', body: JSON.stringify(body) });
            if (res.ok) { closeModal(); loadInvoices(); } else { const err = await res.json(); alert(err.message || JSON.stringify(err)); }
          } catch(ex) { alert('Error creating invoice: ' + ex.message); console.error(ex); }
}

function setupCustomerAutocomplete() {
    const input = document.getElementById('if_customer_search');
    const dropdown = document.getElementById('customerDropdown');
    const newPanel = document.getElementById('newCustomerPanel');

    input.addEventListener('input', () => {
        selectedCustomerId = null;
        document.getElementById('if_customer_id').value = '';
        const q = input.value.toLowerCase().trim();
        if (q.length < 1) { dropdown.style.display = 'none'; newPanel.style.display = 'none'; return; }
        const matches = allCustomers.filter(c =>
            c.customerName.toLowerCase().includes(q) || (c.mobileNumber && c.mobileNumber.includes(q))
        ).slice(0, 8);

        let html = matches.map(c =>
            `<div class="ac-item" data-id="${c.id}" data-name="${c.customerName}">${c.customerName} <span style="color:#888;font-size:0.85em">(${c.mobileNumber})</span></div>`
        ).join('');
        html += `<div class="ac-item ac-new">+ Create new customer "${input.value.trim()}"</div>`;
        dropdown.innerHTML = html;
        dropdown.style.display = 'block';

        dropdown.querySelectorAll('.ac-item').forEach(item => {
            item.addEventListener('click', () => {
                if (item.classList.contains('ac-new')) {
                    newPanel.style.display = 'block';
                    selectedCustomerId = null;
                    dropdown.style.display = 'none';
                } else {
                    selectedCustomerId = parseInt(item.dataset.id);
                    input.value = item.dataset.name;
                    document.getElementById('if_customer_id').value = selectedCustomerId;
                    newPanel.style.display = 'none';
                    dropdown.style.display = 'none';
                }
            });
        });
    });

    document.addEventListener('click', (e) => {
        if (!e.target.closest('#if_customer_search') && !e.target.closest('#customerDropdown')) {
            dropdown.style.display = 'none';
        }
    });
}

let itemCount = 0;
function addInvoiceItem() {
    itemCount++;
    const div = document.createElement('div');
    div.className = 'inv-item';
    div.style.cssText = 'background:#f8f9fa; padding:10px; border-radius:6px; margin-bottom:8px;';
    const options = allProducts.map(p => `<option value="${p.id}">${p.productName} (₹${p.unitPrice}, GST ${p.gstPercentage}%)</option>`).join('');
    div.innerHTML = `
        <div class="form-row" style="margin-bottom:6px">
            <div class="form-group" style="margin-bottom:0;flex:2">
                <select class="ii-product-select" style="width:100%;padding:8px;border:1px solid #ddd;border-radius:4px;">
                    <option value="" disabled selected>-- Select Product --</option>
                    ${options}
                    <option value="__new__">+ Add New Product</option>
                </select>
            </div>
            <div class="form-group" style="margin-bottom:0"><input class="ii-qty" type="number" placeholder="Qty" value="1" min="1" style="width:100%;padding:8px;border:1px solid #ddd;border-radius:4px;"></div>
            <div class="form-group" style="margin-bottom:0"><input class="ii-price" type="number" step="0.01" placeholder="Unit Price" style="width:100%;padding:8px;border:1px solid #ddd;border-radius:4px;"></div>
            <div class="form-group" style="margin-bottom:0"><input class="ii-gst" type="number" step="0.01" placeholder="GST%" value="18" style="width:100%;padding:8px;border:1px solid #ddd;border-radius:4px;"></div>
            <div style="display:flex;align-items:end"><button type="button" class="btn btn-sm btn-danger" onclick="this.closest('.inv-item').remove()">✕</button></div>
        </div>
        <div class="ii-new-product-fields" style="display:none;">
            <div class="form-row">
                <div class="form-group"><label>New Product Name *</label><input class="ii-new-name" placeholder="Product name"></div>
                <div class="form-group"><label>Category</label><input class="ii-new-cat" placeholder="Category" value="General"></div>
            </div>
        </div>`;
    document.getElementById('invoiceItems').appendChild(div);

    const sel = div.querySelector('.ii-product-select');
    sel.addEventListener('change', () => {
        const v = sel.value;
        const newFields = div.querySelector('.ii-new-product-fields');
        if (v === '__new__') {
            newFields.style.display = 'block';
            div.querySelector('.ii-price').value = '';
            div.querySelector('.ii-gst').value = '18';
        } else {
            newFields.style.display = 'none';
            const prod = allProducts.find(p => p.id === parseInt(v));
            if (prod) {
                div.querySelector('.ii-price').value = prod.unitPrice;
                div.querySelector('.ii-gst').value = prod.gstPercentage;
            }
        }
    });
}

// Payments
async function loadPayments() {
    const res = await api(`${API}/payments`);
    const data = await res.json();
    const tbody = document.getElementById('paymentsTable');
    tbody.innerHTML = (data || []).map(p => `<tr>
        <td>${p.invoice?.invoiceNumber || '-'}</td><td>${p.customer?.customerName || '-'}</td>
        <td>₹${formatNum(p.amount)}</td><td>${p.paymentMethod}</td>
        <td>${p.transactionReference || '-'}</td><td>${formatDate(p.createdAt)}</td>
    </tr>`).join('');
}

function showPaymentForm() {
    document.getElementById('modalTitle').textContent = 'Record Payment';
    document.getElementById('modalBody').innerHTML = `
        <form id="paymentForm">
            <div class="form-row">
                <div class="form-group"><label>Invoice ID *</label><input type="number" id="pf_inv" required></div>
                <div class="form-group"><label>Customer ID *</label><input type="number" id="pf_cust" required></div>
            </div>
            <div class="form-row">
                <div class="form-group"><label>Amount *</label><input type="number" step="0.01" id="pf_amt" required></div>
                <div class="form-group"><label>Method *</label>
                    <select id="pf_method"><option>CASH</option><option>UPI</option><option>BANK_TRANSFER</option><option>CARD</option></select>
                </div>
            </div>
            <div class="form-group"><label>Transaction Ref</label><input id="pf_ref"></div>
            <div class="form-group"><label>Notes</label><textarea id="pf_notes"></textarea></div>
            <button type="submit" class="btn btn-primary">Record Payment</button>
        </form>`;
    document.getElementById('paymentForm').onsubmit = submitPayment;
    openModal();
}

function showPaymentFormForInvoice(invoiceId, customerId, invoiceNum) {
    showPaymentForm();
    setTimeout(() => {
        document.getElementById('pf_inv').value = invoiceId;
        document.getElementById('pf_cust').value = customerId;
    }, 50);
}

async function submitPayment(e) {
    e.preventDefault();
    const body = { invoiceId: parseInt(gv('pf_inv')), customerId: parseInt(gv('pf_cust')), amount: parseFloat(gv('pf_amt')), paymentMethod: gv('pf_method'), transactionReference: gv('pf_ref'), notes: gv('pf_notes') };
    const res = await api(`${API}/payments`, { method:'POST', body: JSON.stringify(body) });
    if (res.ok) { closeModal(); loadPayments(); loadDashboard(); } else { const err = await res.json(); alert(err.message); }
}

// Reports
async function loadDailySales() {
    const res = await api(`${API}/reports/sales/daily`);
    const data = await res.json();
    showReport('Daily Sales Report', `
        <p><strong>Date:</strong> ${data.date}</p>
        <p><strong>Total Sales:</strong> ₹${formatNum(data.totalSales)}</p>
        <p><strong>Transactions:</strong> ${data.totalTransactions}</p>
        <h5 style="margin-top:12px">By Payment Mode:</h5>
        ${Object.entries(data.paymentModeBreakdown || {}).map(([k,v]) => `<p>${k}: ₹${formatNum(v)}</p>`).join('')}
    `);
}

async function loadOutstandingDues() {
    const res = await api(`${API}/reports/outstanding-dues`);
    const data = await res.json();
    showReport('Outstanding Dues', `
        <table class="table"><thead><tr><th>Invoice</th><th>Customer</th><th>Pending</th><th>Due Date</th></tr></thead>
        <tbody>${(data || []).map(d => `<tr><td>${d.invoiceNumber}</td><td>${d.customerName}</td><td>₹${formatNum(d.pendingAmount)}</td><td>${d.dueDate||'-'}</td></tr>`).join('')}</tbody></table>
    `);
}

async function loadGstReport() {
    const res = await api(`${API}/reports/gst`);
    const data = await res.json();
    const totalGst = (data || []).reduce((s,d) => s + (d.gstAmount || 0), 0);
    showReport('GST Report', `
        <p><strong>Total GST Collected:</strong> ₹${formatNum(totalGst)}</p>
        <table class="table"><thead><tr><th>Invoice</th><th>Customer</th><th>Amount</th><th>GST</th></tr></thead>
        <tbody>${(data || []).slice(0,20).map(d => `<tr><td>${d.invoiceNumber}</td><td>${d.customerName}</td><td>₹${formatNum(d.totalAmount)}</td><td>₹${formatNum(d.gstAmount)}</td></tr>`).join('')}</tbody></table>
    `);
}

async function loadPaymentAnalytics() {
    const res = await api(`${API}/reports/payment-analytics`);
    const data = await res.json();
    showReport('Payment Analytics', `
        <p><strong>Total Payments:</strong> ${data.totalPayments}</p>
        <h5 style="margin-top:12px">By Mode:</h5>
        ${Object.entries(data.amountByMode || {}).map(([k,v]) => `<p>${k}: ₹${formatNum(v)} (${data.countByMode[k]} txns)</p>`).join('')}
    `);
}

function showReport(title, html) {
    document.getElementById('reportContent').style.display = 'block';
    document.getElementById('reportTitle').textContent = title;
    document.getElementById('reportBody').innerHTML = html;
}

// Utils
function openModal() { document.getElementById('modal').classList.add('active'); }
function closeModal() { document.getElementById('modal').classList.remove('active'); }
function gv(id) { return document.getElementById(id).value; }
function formatNum(n) { return Number(n || 0).toLocaleString('en-IN', {minimumFractionDigits: 0, maximumFractionDigits: 2}); }
function formatDate(d) { return d ? new Date(d).toLocaleDateString('en-IN') : '-'; }
function statusBadge(s) {
    const map = { DRAFT:'badge-draft', PARTIALLY_PAID:'badge-partial', PAID:'badge-paid', OVERDUE:'badge-overdue', CANCELLED:'badge-cancelled' };
    return `<span class="badge ${map[s] || ''}">${s}</span>`;
}
function debounce(fn, ms) { let t; return (...a) => { clearTimeout(t); t = setTimeout(() => fn(...a), ms); }; }
