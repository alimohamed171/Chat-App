package com.iti.jets.common.util;

public class ValidationUtility {

    public static boolean isValidPhoneNumber(String phoneNumber) {
        // Add regex for phone validation
        return phoneNumber != null && phoneNumber.matches("^\\+?[1-9]\\d{1,14}$");
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    public static boolean isStrongPassword(String password) {
        // At least 8 chars, 1 upper, 1 lower, 1 digit, 1 special
        return password != null && password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");
    }
}
