package dev.matheuscruz.presentation.data;

public interface PhoneNumber {

    /** Empty is accepted here because {@code @NotBlank} already reports it. */
    String PATTERN = "|\\+?[0-9]{8,15}";

    /** WhatsApp identifies senders by digits only. */
    static String normalize(String phoneNumber) {
        return phoneNumber.replace("+", "");
    }
}
