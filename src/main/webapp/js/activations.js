// Validate Session Access
API.checkAccess();

let activationsList = [];

document.addEventListener('DOMContentLoaded', async () => {
    await fetchActivations();

    const searchInput = document.getElementById('search-activations');
    if (searchInput) {
        searchInput.addEventListener('input', (e) => {
            const query = e.target.value.toLowerCase();
            const filtered = activationsList.filter(a => 
                a.customerName.toLowerCase().includes(query) || 
                a.serviceName.toLowerCase().includes(query) || 
                a.activationStatus.toLowerCase().includes(query)
            );
            renderActivations(filtered);
        });
    }
});

async function fetchActivations() {
    try {
        const result = await API.get('/activations');
        activationsList = result.data || [];
        renderActivations(activationsList);
    } catch (e) {
        console.error('Failed to load activations:', e);
    }
}

function renderActivations(list) {
    const tbody = document.getElementById('activations-tbody');
    if (!tbody) return;

    tbody.innerHTML = '';
    if (list.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted" style="padding: 30px;">No active service order implementations yet.</td></tr>';
        return;
    }

    list.forEach(a => {
        const tr = document.createElement('tr');
        
        let actionButtons = '';
        const status = a.activationStatus.toUpperCase();

        if (status === 'ACTIVE') {
            actionButtons = `
                <button class="btn btn-secondary btn-sm" onclick="suspendService(${a.activationId})">Suspend</button>
                <button class="btn btn-danger btn-sm" onclick="deactivateService(${a.activationId})">Deactivate</button>
            `;
        } else if (status === 'SUSPENDED') {
            actionButtons = `
                <button class="btn btn-success btn-sm" onclick="resumeService(${a.activationId})">Resume</button>
                <button class="btn btn-danger btn-sm" onclick="deactivateService(${a.activationId})">Deactivate</button>
            `;
        } else if (status === 'INACTIVE') {
            actionButtons = `
                <button class="btn btn-danger btn-sm" onclick="deactivateService(${a.activationId})">Deactivate</button>
            `;
        } else if (status === 'TERMINATED') {
            actionButtons = `<span class="text-muted" style="font-size: 12px;">Service Terminated</span>`;
        }

        tr.innerHTML = `
            <td>#${a.activationId}</td>
            <td style="font-weight: 600;">${escapeHTML(a.customerName)}</td>
            <td style="font-weight: 500;">${escapeHTML(a.serviceName)}</td>
            <td><span class="badge badge-${a.activationStatus.toLowerCase()}">${a.activationStatus}</span></td>
            <td style="font-size: 12px; color: var(--text-muted);">${a.activationDate}</td>
            <td>${actionButtons}</td>
        `;
        tbody.appendChild(tr);
    });
}

async function suspendService(id) {
    if (confirm('Are you sure you want to suspend this service? The customer will temporarily lose access.')) {
        try {
            await API.post(`/activations/${id}/suspend`);
            await fetchActivations();
        } catch (e) {
            alert(e.message || 'Failed to suspend service');
        }
    }
}

async function resumeService(id) {
    if (confirm('Resume service access for this customer?')) {
        try {
            await API.post(`/activations/${id}/resume`);
            await fetchActivations();
        } catch (e) {
            alert(e.message || 'Failed to resume service');
        }
    }
}

async function deactivateService(id) {
    if (confirm('Are you sure you want to deactivate/terminate this service? This action is permanent.')) {
        try {
            await API.post(`/activations/${id}/deactivate`);
            await fetchActivations();
        } catch (e) {
            alert(e.message || 'Failed to deactivate service');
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
