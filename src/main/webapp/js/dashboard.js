// Validate Session Access
API.checkAccess();

document.addEventListener('DOMContentLoaded', async () => {
    // Initial fetch of analytical statistics
    await loadDashboardStats();
});

async function loadDashboardStats() {
    const totalCustomersEl = document.getElementById('stat-total-customers');
    const activeServicesEl = document.getElementById('stat-active-services');
    const pendingOrdersEl = document.getElementById('stat-pending-orders');
    const activeActivationsEl = document.getElementById('stat-active-activations');
    const logPanelEl = document.getElementById('log-panel');

    try {
        const response = await API.get('/dashboard');
        const data = response.data;

        // Render total statistics counters
        if (totalCustomersEl) totalCustomersEl.textContent = data.totalCustomers || 0;
        if (activeServicesEl) activeServicesEl.textContent = data.activeServices || 0;
        
        // Orders counters
        if (pendingOrdersEl) {
            const pending = data.orders ? (data.orders.PENDING || 0) : 0;
            pendingOrdersEl.textContent = pending;
        }

        // Activations counters
        if (activeActivationsEl) {
            const activeAct = data.activations ? (data.activations.ACTIVE || 0) : 0;
            activeActivationsEl.textContent = activeAct;
        }

        // Render recent audit logs
        if (logPanelEl && data.recentLogs) {
            logPanelEl.innerHTML = '';
            if (data.recentLogs.length === 0) {
                logPanelEl.innerHTML = '<div class="text-muted text-center" style="font-size: 13px; padding: 20px;">No operational actions logged yet.</div>';
                return;
            }
            
            data.recentLogs.forEach(log => {
                const logItem = document.createElement('div');
                // Customize styling based on operator role or system actions
                const isSystem = log.username.toLowerCase() === 'admin';
                logItem.className = `log-item ${isSystem ? 'log-system' : 'log-operator'}`;
                
                logItem.innerHTML = `
                    <div class="log-meta">
                        <span class="log-user">${log.username}</span>
                        <span class="log-time">${log.createdAt}</span>
                    </div>
                    <div class="log-text">${escapeHTML(log.action)}</div>
                `;
                logPanelEl.appendChild(logItem);
            });
        }
    } catch (e) {
        console.error('Error fetching dashboard stats:', e);
    }
}

// Helper to escape HTML characters and prevent injection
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
