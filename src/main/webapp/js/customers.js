// Check Session Access
API.checkAccess();

let customersList = [];

document.addEventListener('DOMContentLoaded', async () => {
    await fetchCustomers();

    const searchInput = document.getElementById('search-customers');
    if (searchInput) {
        searchInput.addEventListener('input', (e) => {
            const query = e.target.value.toLowerCase();
            const filtered = customersList.filter(c => 
                c.firstName.toLowerCase().includes(query) || 
                c.lastName.toLowerCase().includes(query) || 
                c.email.toLowerCase().includes(query) || 
                (c.phoneNumber && c.phoneNumber.includes(query))
            );
            renderCustomers(filtered);
        });
    }

    // Modal forms handling
    const addBtn = document.getElementById('btn-add-customer');
    const modal = document.getElementById('customer-modal');
    const closeBtn = modal.querySelector('.close-btn');
    const cancelBtn = document.getElementById('btn-cancel');
    const form = document.getElementById('customer-form');

    if (addBtn && modal) {
        addBtn.addEventListener('click', () => {
            document.getElementById('modal-title').textContent = 'Add New Customer';
            form.reset();
            document.getElementById('customer-id').value = '';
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
            const idVal = document.getElementById('customer-id').value;
            const customerData = {
                firstName: document.getElementById('first-name').value.trim(),
                lastName: document.getElementById('last-name').value.trim(),
                email: document.getElementById('email').value.trim(),
                phoneNumber: document.getElementById('phone-number').value.trim()
            };

            const errorMsg = document.getElementById('form-error');
            errorMsg.textContent = '';

            try {
                if (idVal) {
                    customerData.customerId = parseInt(idVal);
                    await API.put('/customers', customerData);
                } else {
                    await API.post('/customers', customerData);
                }
                closeModal();
                await fetchCustomers();
            } catch (err) {
                errorMsg.textContent = err.message || 'Operation failed';
            }
        });
    }
});

async function fetchCustomers() {
    try {
        const result = await API.get('/customers');
        customersList = result.data || [];
        renderCustomers(customersList);
    } catch (e) {
        console.error('Failed to load customers:', e);
    }
}

function renderCustomers(list) {
    const tbody = document.getElementById('customers-tbody');
    if (!tbody) return;

    tbody.innerHTML = '';
    if (list.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted" style="padding: 30px;">No customers found.</td></tr>';
        return;
    }

    list.forEach(c => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>#${c.customerId}</td>
            <td style="font-weight: 600;">${escapeHTML(c.firstName)} ${escapeHTML(c.lastName)}</td>
            <td>${escapeHTML(c.email)}</td>
            <td>${escapeHTML(c.phoneNumber || '-')}</td>
            <td style="font-size: 12px; color: var(--text-muted);">${c.createdAt}</td>
            <td>
                <button class="btn btn-secondary btn-sm" onclick="editCustomer(${c.customerId})">Edit</button>
                <button class="btn btn-danger btn-sm" onclick="deleteCustomer(${c.customerId})">Delete</button>
            </td>
        `;
        tbody.appendChild(tr);
    });
}

function editCustomer(id) {
    const customer = customersList.find(c => c.customerId === id);
    if (!customer) return;

    document.getElementById('modal-title').textContent = 'Edit Customer Details';
    document.getElementById('customer-id').value = customer.customerId;
    document.getElementById('first-name').value = customer.firstName;
    document.getElementById('last-name').value = customer.lastName;
    document.getElementById('email').value = customer.email;
    document.getElementById('phone-number').value = customer.phoneNumber || '';
    
    document.getElementById('form-error').textContent = '';
    document.getElementById('customer-modal').classList.add('show');
}

async function deleteCustomer(id) {
    if (confirm('Are you sure you want to delete this customer? This will also cancel all associated orders.')) {
        try {
            await API.delete(`/customers/${id}`);
            await fetchCustomers();
        } catch (e) {
            alert(e.message || 'Failed to delete customer');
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
