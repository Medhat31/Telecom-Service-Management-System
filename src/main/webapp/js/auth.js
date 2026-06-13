document.addEventListener('DOMContentLoaded', () => {
    const loginForm = document.getElementById('login-form');
    const togglePasswordBtn = document.getElementById('toggle-password');
    const passwordInput = document.getElementById('password');
    const loginError = document.getElementById('login-error');
    const submitBtn = document.getElementById('submit-btn');

    // Toggle password visibility (show/hide password characters)
    if (togglePasswordBtn && passwordInput) {
        togglePasswordBtn.addEventListener('click', () => {
            const isPassword = passwordInput.getAttribute('type') === 'password';
            passwordInput.setAttribute('type', isPassword ? 'text' : 'password');
            
            // Toggle eye svg icon
            if (isPassword) {
                togglePasswordBtn.innerHTML = `
                    <svg fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.88 9.88l-3.29-3.29m7.532 7.532l3.29 3.29M3 3l18 18"></path>
                    </svg>
                `;
            } else {
                togglePasswordBtn.innerHTML = `
                    <svg fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path>
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"></path>
                    </svg>
                `;
            }
        });
    }

    // Handle form submission
    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const username = document.getElementById('username').value.trim();
            const password = passwordInput.value;

            if (!username || !password) {
                loginError.textContent = 'Please fill out all credentials';
                return;
            }

            try {
                loginError.textContent = '';
                submitBtn.disabled = true;
                submitBtn.textContent = 'Authenticating Session...';

                const result = await API.post('/auth/login', { username, password });
                
                // Store token in client storage
                API.setToken(result.data.token);
                
                // Redirect to system dashboard
                window.location.href = '/Service_Management_System/dashboard.html';
            } catch (err) {
                loginError.textContent = err.message || 'Authentication failed. Please verify credentials.';
                submitBtn.disabled = false;
                submitBtn.textContent = 'Authenticate Session →';
            }
        });
    }
});
