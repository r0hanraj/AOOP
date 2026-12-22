/**
 * All-or-nothing immutable Value Object for Postal Addresses.
 * Either a user has NO PostalAddress (Optional.empty()) or a COMPLETE PostalAddress
 * with non-blank street, city, postalCode, and country. Partial addresses are impossible.
 */
public record PostalAddress(String street, String city, String postalCode, String country) {
    public PostalAddress {
        if (street == null || street.isBlank()) {
            throw new IllegalArgumentException("Street must not be blank.");
        }
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("City must not be blank.");
        }
        if (postalCode == null || postalCode.isBlank()) {
            throw new IllegalArgumentException("Postal code must not be blank.");
        }
        if (country == null || country.isBlank()) {
            throw new IllegalArgumentException("Country must not be blank.");
        }
        street = street.trim();
        city = city.trim();
        postalCode = postalCode.trim().toUpperCase();
        country = country.trim();
    }

    @Override
    public String toString() {
        return street + ", " + city + " - " + postalCode + ", " + country;
    }
}
