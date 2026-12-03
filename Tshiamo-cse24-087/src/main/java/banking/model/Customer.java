package banking.model;

public record Customer(long id, String firstName, String lastName, String address,
                       String employerName, String employerAddress) {
    public String fullName() { return firstName + " " + lastName; }
    public boolean hasEmploymentDetails() {
        return employerName != null && !employerName.isBlank() && employerAddress != null && !employerAddress.isBlank();
    }
}
