document.addEventListener('DOMContentLoaded', () => {
    const registerForm = document.getElementById('register-form');
    const togglePasswordBtn = document.getElementById('toggle-password');
    const passwordInput = document.getElementById('password');
    const errorEl = document.getElementById('register-error');
    const successEl = document.getElementById('register-success');
    const submitBtn = document.getElementById('submit-btn');

    // Toggle password visibility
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

    // Handle form submit
    if (registerForm) {
        registerForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const username = document.getElementById('username').value.trim();
            const email = document.getElementById('email').value.trim();
            const password = passwordInput.value;

            errorEl.textContent = '';
            successEl.textContent = '';
            successEl.style.display = 'none';

            if (!username || !email || !password) {
                errorEl.textContent = 'Please fill out all fields.';
                return;
            }

            try {
                submitBtn.disabled = true;
                submitBtn.textContent = 'Registering account...';

                await API.post('/auth/register', { username, email, password });

                successEl.textContent = 'Registration successful! Redirecting to login...';
                successEl.style.display = 'block';

                setTimeout(() => {
                    window.location.href = '/Service_Management_System/login.html';
                }, 2000);

            } catch (err) {
                errorEl.textContent = err.message || 'Registration failed. Username may already exist.';
                submitBtn.disabled = false;
                submitBtn.textContent = 'Create Operator Account';
            }
        });
    }
});
