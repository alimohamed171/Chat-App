package com.iti.jets.common.util;

import java.time.LocalDate;

public class ValidationUtility {

    public static boolean isValidPhoneNumber(String phoneNumber) {
        return phoneNumber != null
                && phoneNumber.length() == 11
                && phoneNumber.startsWith("01")
                && phoneNumber.matches("\\d+"); // All digits
    }


    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w.-]+@[\\w.-]+\\.\\w+$");
    }

    public static boolean isStrongPassword(String password) {
        // At least 8 chars and at least one letter (upper or lower case)
        return password != null && password.matches("^(?=.*[A-Za-z]).{8,}$");
    }

    public static boolean isValidDateOfBirth(LocalDate dob){
        return dob != null && dob.isBefore(LocalDate.now().minusYears(3));
    }
}
