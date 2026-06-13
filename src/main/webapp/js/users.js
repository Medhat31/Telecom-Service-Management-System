// Validate Session Access & Admin rights
const loggedUser = API.checkAccess();
if (loggedUser && loggedUser.role.toLowerCase() !== 'admin') {
    window.location.href = '/Service_Management_System/dashboard.html';
}

let usersList = [];

document.addEventListener('DOMContentLoaded', async () => {
    await fetchUsers();

    // Modal elements for user management
    const addBtn = document.getElementById('btn-add-user');
    const modal = document.getElementById('user-modal');
    const closeBtn = modal.querySelector('.close-btn');
    const cancelBtn = document.getElementById('btn-cancel');
    const form = document.getElementById('user-form');

    if (addBtn && modal) {
        addBtn.addEventListener('click', () => {
            document.getElementById('modal-title').textContent = 'Add New Operator';
            form.reset();
            document.getElementById('user-id').value = '';
            // Show password row for new user, hide or disable for edit
            document.getElementById('password-group').style.display = 'block';
            document.getElementById('password').required = true;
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
            const idVal = document.getElementById('user-id').value;
            const userData = {
                username: document.getElementById('username').value.trim(),
                email: document.getElementById('email').value.trim(),
                roleId: parseInt(document.getElementById('role-select').value)
            };

            const errorMsg = document.getElementById('form-error');
            errorMsg.textContent = '';

            try {
                if (idVal) {
                    userData.userId = parseInt(idVal);
                    await API.put('/users', userData);
                } else {
                    userData.passwordHash = document.getElementById('password').value; // sent plain, hashed on backend
                    await API.post('/users', userData);
                }
                closeModal();
                await fetchUsers();
            } catch (err) {
                errorMsg.textContent = err.message || 'Operation failed';
            }
        });
    }
});

async function fetchUsers() {
    try {
        const result = await API.get('/users');
        usersList = result.data || [];
        renderUsers(usersList);
    } catch (e) {
        console.error('Failed to load users:', e);
    }
}

function renderUsers(list) {
    const tbody = document.getElementById('users-tbody');
    if (!tbody) return;

    tbody.innerHTML = '';
    list.forEach(u => {
        const tr = document.createElement('tr');
        
        // Disable delete for self
        const isSelf = loggedUser && loggedUser.userId === u.userId;
        const deleteButton = isSelf 
            ? `<span class="text-muted" style="font-size: 11px;">Active Account (Self)</span>`
            : `<button class="btn btn-danger btn-sm" onclick="deleteUser(${u.userId})">Delete</button>`;

        tr.innerHTML = `
            <td>#${u.userId}</td>
            <td style="font-weight: 600;">${escapeHTML(u.username)}</td>
            <td>${escapeHTML(u.email)}</td>
            <td><span class="badge ${u.roleName.toLowerCase() === 'admin' ? 'badge-approved' : 'badge-suspended'}">${u.roleName}</span></td>
            <td style="font-size: 12px; color: var(--text-muted);">${u.createdAt}</td>
            <td>
                <button class="btn btn-secondary btn-sm" onclick="editUser(${u.userId})">Edit</button>
                ${deleteButton}
            </td>
        `;
        tbody.appendChild(tr);
    });
}

function editUser(id) {
    const u = usersList.find(item => item.userId === id);
    if (!u) return;

    document.getElementById('modal-title').textContent = 'Edit Operator Details';
    document.getElementById('user-id').value = u.userId;
    document.getElementById('username').value = u.username;
    document.getElementById('email').value = u.email;
    document.getElementById('role-select').value = u.roleId;

    // Hide password field when editing details
    document.getElementById('password-group').style.display = 'none';
    document.getElementById('password').required = false;

    document.getElementById('form-error').textContent = '';
    document.getElementById('user-modal').classList.add('show');
}

async function deleteUser(id) {
    if (confirm('Are you sure you want to delete this operator account?')) {
        try {
            await API.delete(`/users/${id}`);
            await fetchUsers();
        } catch (e) {
            alert(e.message || 'Failed to delete user');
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
