package com.foodrecovery.dto;

final class ProfileFormats {
    private ProfileFormats() {}

    static final String PHONE = "\\+?(?=(?:[ ().-]*[0-9]){7,15}[ ().-]*$)[0-9 ().-]{7,31}";
    static final String PHONE_MESSAGE = "Enter a phone number with 7 to 15 digits.";
    static final String POSTAL_CODE = "(?=.*[0-9])[A-Za-z0-9][A-Za-z0-9 -]{1,14}[A-Za-z0-9]";
    static final String POSTAL_MESSAGE = "Use 3 to 16 letters, numbers, spaces or hyphens, including a digit.";
}
