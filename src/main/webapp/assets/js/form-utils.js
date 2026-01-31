class FormUtils {
  static validateUsername(value) {
    if (!value) {
      return { isValid: false, message: 'Username is required' };
    }
    return { isValid: true };
  }

  static validatePassword(value) {
    if (!value) {
      return { isValid: false, message: 'Password is required' };
    }
    return { isValid: true };
  }

  static showError(fieldName, message) {
    const field = document.getElementById(fieldName);
    const formGroup = field?.closest('.form-group');
    const errorElement = document.getElementById(fieldName + 'Error');

    if (formGroup && errorElement) {
      formGroup.classList.add('error');
      errorElement.textContent = message;
      errorElement.classList.add('show');

      field.style.animation = 'shake 0.5s ease-in-out';
      setTimeout(() => {
        field.style.animation = '';
      }, 500);
    }
  }

  static clearError(fieldName) {
    const field = document.getElementById(fieldName);
    const formGroup = field?.closest('.form-group');
    const errorElement = document.getElementById(fieldName + 'Error');

    if (formGroup && errorElement) {
      formGroup.classList.remove('error');
      errorElement.classList.remove('show');
      setTimeout(() => {
        errorElement.textContent = '';
      }, 300);
    }
  }

  static setupFloatingLabels(form) {
    const inputs = form.querySelectorAll('input');
    inputs.forEach((input) => {
      if (input.value.trim() !== '') {
        input.classList.add('has-value');
      }

      input.addEventListener('input', () => {
        if (input.value.trim() !== '') {
          input.classList.add('has-value');
        } else {
          input.classList.remove('has-value');
        }
      });
    });
  }

  static setupPasswordToggle(passwordInput, toggleButton) {
    if (toggleButton && passwordInput) {
      toggleButton.addEventListener('click', () => {
        const isPassword = passwordInput.type === 'password';
        const eyeIcon = toggleButton.querySelector('.eye-icon');

        passwordInput.type = isPassword ? 'text' : 'password';
        if (eyeIcon) {
          eyeIcon.classList.toggle('show-password', isPassword);
        }

        toggleButton.style.transform = 'scale(0.9)';
        setTimeout(() => {
          toggleButton.style.transform = 'scale(1)';
        }, 150);

        passwordInput.focus();
      });
    }
  }
}
