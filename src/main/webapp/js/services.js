// Validate Session Access
API.checkAccess();

let servicesList = [];

document.addEventListener('DOMContentLoaded', async () => {
    await fetchServices();

    const searchInput = document.getElementById('search-services');
    if (searchInput) {
        searchInput.addEventListener('input', (e) => {
            const query = e.target.value.toLowerCase();
            const filtered = servicesList.filter(s => 
                s.serviceName.toLowerCase().includes(query) || 
                s.description.toLowerCase().includes(query)
            );
            renderServices(filtered);
        });
    }

    // Modal logic
    const addBtn = document.getElementById('btn-add-service');
    const modal = document.getElementById('service-modal');
    const closeBtn = modal.querySelector('.close-btn');
    const cancelBtn = document.getElementById('btn-cancel');
    const form = document.getElementById('service-form');

    if (addBtn && modal) {
        addBtn.addEventListener('click', () => {
            document.getElementById('modal-title').textContent = 'Add New Service';
            form.reset();
            document.getElementById('service-id').value = '';
            document.getElementById('status').value = 'ACTIVE';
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
            const idVal = document.getElementById('service-id').value;
            const serviceData = {
                serviceName: document.getElementById('service-name').value.trim(),
                description: document.getElementById('description').value.trim(),
                monthlyPrice: parseFloat(document.getElementById('monthly-price').value),
                status: document.getElementById('status').value
            };

            const errorMsg = document.getElementById('form-error');
            errorMsg.textContent = '';

            try {
                if (idVal) {
                    serviceData.serviceId = parseInt(idVal);
                    await API.put('/services', serviceData);
                } else {
                    await API.post('/services', serviceData);
                }
                closeModal();
                await fetchServices();
            } catch (err) {
                errorMsg.textContent = err.message || 'Operation failed';
            }
        });
    }
});

async function fetchServices() {
    try {
        const result = await API.get('/services');
        servicesList = result.data || [];
        renderServices(servicesList);
    } catch (e) {
        console.error('Failed to load services:', e);
    }
}

function renderServices(list) {
    const tbody = document.getElementById('services-tbody');
    if (!tbody) return;

    tbody.innerHTML = '';
    if (list.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted" style="padding: 30px;">No services found.</td></tr>';
        return;
    }

    const user = API.getUser();
    const isAdmin = user && user.role.toLowerCase() === 'admin';

    list.forEach(s => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>#${s.serviceId}</td>
            <td style="font-weight: 600;">${escapeHTML(s.serviceName)}</td>
            <td style="color: var(--text-muted); font-size: 13px;">${escapeHTML(s.description || '-')}</td>
            <td style="font-weight: 600; color: var(--primary);">$${s.monthlyPrice.toFixed(2)}</td>
            <td><span class="badge badge-${s.status.toLowerCase()}">${s.status}</span></td>
            <td>
                ${isAdmin ? `
                    <button class="btn btn-secondary btn-sm" onclick="editService(${s.serviceId})">Edit</button>
                    <button class="btn btn-danger btn-sm" onclick="deleteService(${s.serviceId})">Delete</button>
                ` : `<span class="text-muted" style="font-size: 12px;">Admin Action Only</span>`}
            </td>
        `;
        tbody.appendChild(tr);
    });
}

function editService(id) {
    const s = servicesList.find(item => item.serviceId === id);
    if (!s) return;

    document.getElementById('modal-title').textContent = 'Edit Service Catalog Item';
    document.getElementById('service-id').value = s.serviceId;
    document.getElementById('service-name').value = s.serviceName;
    document.getElementById('description').value = s.description || '';
    document.getElementById('monthly-price').value = s.monthlyPrice;
    document.getElementById('status').value = s.status;

    document.getElementById('form-error').textContent = '';
    document.getElementById('service-modal').classList.add('show');
}

async function deleteService(id) {
    if (confirm('Are you sure you want to delete this service from the catalog?')) {
        try {
            await API.delete(`/services/${id}`);
            await fetchServices();
        } catch (e) {
            alert(e.message || 'Failed to delete service catalog item');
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
