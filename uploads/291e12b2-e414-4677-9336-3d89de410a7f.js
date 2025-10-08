// ===== FIȘIERUL: src/utils/validators.js =====
export const validateEmail = (email) => {
    const emailRegex = /^[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}$/i;
    return emailRegex.test(email);
};

export const validateUsername = (username) => {
    return username && username.length >= 3 && username.length <= 50;
};

export const validatePassword = (password) => {
    return password && password.length >= 6;
};

export const validateRequired = (value) => {
    return value && value.trim().length > 0;
};

export const validateGroupName = (name) => {
    return name && name.trim().length >= 1 && name.trim().length <= 100;
};