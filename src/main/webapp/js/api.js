// API Base Utilities and JWT Management
const API_BASE = '/Service_Management_System/api';

const API = {
    // JWT management
    getToken() {
        return localStorage.getItem('telecom_token');
    },

    setToken(token) {
        localStorage.setItem('telecom_token', token);
    },

    clearToken() {
        localStorage.removeItem('telecom_token');
    },

    getUser() {
        const token = this.getToken();
        if (!token) return null;
        try {
            // Decodes standard JWT payload
            const base64Url = token.split('.')[1];
            const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
            const jsonPayload = decodeURIComponent(window.atob(base64).split('').map(function(c) {
                return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
            }).join(''));
            return JSON.parse(jsonPayload);
        } catch (e) {
            this.clearToken();
            return null;
        }
    },

    // HTTP methods wrapping
    async request(endpoint, options = {}) {
        const url = `${API_BASE}${endpoint}`;
        
        // Append headers
        options.headers = options.headers || {};
        options.headers['Content-Type'] = 'application/json';
        
        const token = this.getToken();
        if (token) {
            options.headers['Authorization'] = `Bearer ${token}`;
        }

        try {
            const response = await fetch(url, options);
            
            // Auto logout if unauthorized
            if (response.status === 401) {
                this.clearToken();
                // Avoid infinite redirect loop
                if (!window.location.pathname.endsWith('login.html')) {
                    window.location.href = '/Service_Management_System/login.html';
                }
                throw new Error('Session expired or unauthorized');
            }

            const result = await response.json();
            if (!response.ok || !result.success) {
                throw new Error(result.message || 'Request failed');
            }
            return result;
        } catch (error) {
            console.error('API Error:', error.message);
            throw error;
        }
    },

    get(endpoint) {
        return this.request(endpoint, { method: 'GET' });
    },

    post(endpoint, data) {
        return this.request(endpoint, {
            method: 'POST',
            body: JSON.stringify(data)
        });
    },

    put(endpoint, data) {
        return this.request(endpoint, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    },

    delete(endpoint) {
        return this.request(endpoint, { method: 'DELETE' });
    },

    // Session validator for HTML pages
    checkAccess() {
        const user = this.getUser();
        if (!user) {
            this.clearToken();
            window.location.href = '/Service_Management_System/login.html';
            return null;
        }

        // Render User Details in Sidebar
        document.addEventListener('DOMContentLoaded', () => {
            const userNameEl = document.getElementById('sidebar-user-name');
            const userRoleEl = document.getElementById('sidebar-user-role');
            if (userNameEl && user) userNameEl.textContent = user.username;
            if (userRoleEl && user) userRoleEl.textContent = user.role;

            // Handle logout button
            const logoutBtn = document.getElementById('btn-sidebar-logout');
            if (logoutBtn) {
                logoutBtn.addEventListener('click', () => {
                    this.clearToken();
                    window.location.href = '/Service_Management_System/login.html';
                });
            }

            // Hide Admin-only features if operator
            if (user.role && user.role.toLowerCase() !== 'admin') {
                document.querySelectorAll('.admin-only').forEach(el => {
                    el.style.display = 'none';
                });
            }
        });

        return user;
    }
};
