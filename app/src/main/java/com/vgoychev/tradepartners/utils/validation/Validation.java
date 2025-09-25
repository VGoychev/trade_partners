package com.vgoychev.tradepartners.utils.validation;

import android.widget.EditText;
import com.vgoychev.tradepartners.data.model.Contragent;

public class Validation {

    public static ValidationResult validateAndSetContragentData(
            Contragent contragent,
            EditText nameEditText,
            EditText emailEditText,
            EditText phoneEditText,
            EditText bulstatEditText,
            EditText addressEditText) {

        String name = getTextFromEditText(nameEditText);
        if (name.isEmpty()) {
            nameEditText.setError("Name is required");
            nameEditText.requestFocus();
            return new ValidationResult(false, "Name is required");
        }

        if (name.length() < 2) {
            nameEditText.setError("Name must be at least 2 characters long");
            nameEditText.requestFocus();
            return new ValidationResult(false, "Name must be at least 2 characters long");
        }
        contragent.setName(name);

        contragent.setEmail(getTextOrDefault(emailEditText, "N/A"));
        contragent.setPhone(getTextOrDefault(phoneEditText, "N/A"));
        contragent.setBulstat(getTextOrDefault(bulstatEditText, "N/A"));
        contragent.setAddress(getTextOrDefault(addressEditText, "N/A"));


        return new ValidationResult(true, "Validation successful");
    }

    private static String getTextFromEditText(EditText editText) {
        if (editText == null || editText.getText() == null) {
            return "";
        }
        return editText.getText().toString().trim();
    }

    private static String getTextOrDefault(EditText editText, String defaultValue) {
        String text = getTextFromEditText(editText);
        return text.isEmpty() ? defaultValue : text;
    }

    public static ValidationResult validateEmail(EditText emailEditText) {
        String email = getTextFromEditText(emailEditText);


        if (email.isEmpty()) {
            return new ValidationResult(true, "Email is optional");
        }


        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Please enter a valid email address");
            emailEditText.requestFocus();
            return new ValidationResult(false, "Invalid email format");
        }

        return new ValidationResult(true, "Email is valid");
    }

    public static class ValidationResult {
        private final boolean valid;
        private final String message;

        public ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }
    }
}
