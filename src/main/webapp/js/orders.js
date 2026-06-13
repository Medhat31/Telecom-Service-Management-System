// Validate Session Access
API.checkAccess();

let ordersList = [];

document.addEventListener('DOMContentLoaded', async () => {
    await fetchOrders();

    // Modal elements for placing orders
    const addBtn = document.getElementById('btn-add-order');
    const modal = document.getElementById('order-modal');
    const closeBtn = modal.querySelector('.close-btn');
    const cancelBtn = document.getElementById('btn-cancel');
    const form = document.getElementById('order-form');

    if (addBtn && modal) {
        addBtn.addEventListener('click', async () => {
            form.reset();
            document.getElementById('form-error').textContent = '';
            
            // Populate select dropdown options
            await populateDropdowns();
            modal.classList.add('show');
        });
    }

    const closeModal = () => {
        modal.classList.remove('show');
    };

    if (closeBtn) closeBtn.addEventListener('click', closeModal);
    if (cancelBtn) cancelBtn.addEventListener('click', closeModal);

    if (form) {
        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            const orderData = {
                customerId: parseInt(document.getElementById('select-customer').value),
                serviceId: parseInt(document.getElementById('select-service').value)
            };

            const errorMsg = document.getElementById('form-error');
            errorMsg.textContent = '';

            try {
                await API.post('/orders', orderData);
                closeModal();
                await fetchOrders();
            } catch (err) {
                errorMsg.textContent = err.message || 'Failed to place order';
            }
        });
    }
});

async function fetchOrders() {
    try {
        const result = await API.get('/orders');
        ordersList = result.data || [];
        renderOrders(ordersList);
    } catch (e) {
        console.error('Failed to load orders:', e);
    }
}

function renderOrders(list) {
    const tbody = document.getElementById('orders-tbody');
    if (!tbody) return;

    tbody.innerHTML = '';
    if (list.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted" style="padding: 30px;">No service orders placed yet.</td></tr>';
        return;
    }

    const user = API.getUser();
    const isAdmin = user && user.role.toLowerCase() === 'admin';

    list.forEach(o => {
        const tr = document.createElement('tr');
        
        // Actions based on state and user role
        let actionButtons = '';
        if (o.orderStatus === 'PENDING') {
            if (isAdmin) {
                actionButtons = `
                    <button class="btn btn-success btn-sm" onclick="approveOrder(${o.orderId})">Approve</button>
                    <button class="btn btn-danger btn-sm" onclick="rejectOrder(${o.orderId})">Reject</button>
                `;
            } else {
                actionButtons = `
                    <button class="btn btn-secondary btn-sm" onclick="cancelOrder(${o.orderId})">Cancel</button>
                `;
            }
        } else {
            actionButtons = `<span class="text-muted" style="font-size: 12px;">No actions pending</span>`;
        }

        tr.innerHTML = `
            <td>#${o.orderId}</td>
            <td style="font-weight: 600;">${escapeHTML(o.customerName)}</td>
            <td style="font-weight: 500;">${escapeHTML(o.serviceName)}</td>
            <td style="font-weight: 600; color: var(--primary);">$${o.monthlyPrice.toFixed(2)}</td>
            <td><span class="badge badge-${o.orderStatus.toLowerCase()}">${o.orderStatus}</span></td>
            <td>${actionButtons}</td>
        `;
        tbody.appendChild(tr);
    });
}

async function populateDropdowns() {
    const customerSelect = document.getElementById('select-customer');
    const serviceSelect = document.getElementById('select-service');

    if (customerSelect && serviceSelect) {
        customerSelect.innerHTML = '<option value="">Loading customers...</option>';
        serviceSelect.innerHTML = '<option value="">Loading services...</option>';

        try {
            // Load Customers
            const customersRes = await API.get('/customers');
            customerSelect.innerHTML = '<option value="">-- Choose Customer --</option>';
            customersRes.data.forEach(c => {
                const opt = document.createElement('option');
                opt.value = c.customerId;
                opt.textContent = `${c.firstName} ${c.lastName} (${c.email})`;
                customerSelect.appendChild(opt);
            });

            // Load Catalog Services
            const servicesRes = await API.get('/services');
            serviceSelect.innerHTML = '<option value="">-- Choose Telecom Service --</option>';
            servicesRes.data.forEach(s => {
                if (s.status === 'ACTIVE') {
                    const opt = document.createElement('option');
                    opt.value = s.serviceId;
                    opt.textContent = `${s.serviceName} - $${s.monthlyPrice.toFixed(2)}/mo`;
                    serviceSelect.appendChild(opt);
                }
            });
        } catch (e) {
            console.error('Failed to populate dropdown options', e);
        }
    }
}

async function approveOrder(id) {
    if (confirm('Approve this service order? This will automatically trigger service activation.')) {
        try {
            await API.post(`/orders/${id}/approve`);
            await fetchOrders();
        } catch (e) {
            alert(e.message || 'Failed to approve order');
        }
    }
}

async function rejectOrder(id) {
    if (confirm('Are you sure you want to reject this order?')) {
        try {
            await API.post(`/orders/${id}/reject`);
            await fetchOrders();
        } catch (e) {
            alert(e.message || 'Failed to reject order');
        }
    }
}

async function cancelOrder(id) {
    if (confirm('Are you sure you want to cancel this order?')) {
        try {
            await API.post(`/orders/${id}/cancel`);
            await fetchOrders();
        } catch (e) {
            alert(e.message || 'Failed to cancel order');
        }
    }
}

function escapeHTML(str) {
    return str.replace(/[&<>'"]/g, 
        tag => ({
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            "'": '&#39;',
            '"': '&quot;'
        }[tag] || tag)
    );
}
