class AdminLoginForm {
  constructor() {
    this.form = document.getElementById('loginForm');
    if (!this.form) return;

    this.submitBtn = this.form.querySelector('.login-btn');
    this.passwordToggle = document.getElementById('passwordToggle');
    this.passwordInput = document.getElementById('password');
    this.isSubmitting = false;

    this.validators = {
      username: FormUtils.validateUsername,
      password: FormUtils.validatePassword,
    };

    this.init();
  }

  init() {
    this.addEventListeners();
    FormUtils.setupFloatingLabels(this.form);
    FormUtils.setupPasswordToggle(this.passwordInput, this.passwordToggle);
  }

  addEventListeners() {
    this.form.addEventListener('submit', (e) => this.handleSubmit(e));

    Object.keys(this.validators).forEach((fieldName) => {
      const field = document.getElementById(fieldName);
      if (field) {
        field.addEventListener('blur', () => this.validateField(fieldName));
        field.addEventListener('input', () => FormUtils.clearError(fieldName));
      }
    });
  }

  validateField(fieldName) {
    const field = document.getElementById(fieldName);
    const validator = this.validators[fieldName];
    if (!field || !validator) return true;

    const result = validator(field.value.trim(), field);
    if (result.isValid) {
      FormUtils.clearError(fieldName);
    } else {
      FormUtils.showError(fieldName, result.message);
    }

    return result.isValid;
  }

  validateForm() {
    let ok = true;
    Object.keys(this.validators).forEach((fieldName) => {
      if (!this.validateField(fieldName)) ok = false;
    });
    return ok;
  }

  handleSubmit(e) {
    if (this.isSubmitting) {
      e.preventDefault();
      return;
    }

    const valid = this.validateForm();
    if (!valid) {
      e.preventDefault();
      return;
    }

    this.isSubmitting = true;
    if (this.submitBtn) this.submitBtn.classList.add('loading');
  }
}

document.addEventListener('DOMContentLoaded', () => {
  new AdminLoginForm();
});
