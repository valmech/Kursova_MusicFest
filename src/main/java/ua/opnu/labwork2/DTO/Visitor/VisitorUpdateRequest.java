package ua.opnu.labwork2.DTO.Visitor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class VisitorUpdateRequest {

    @NotBlank(message = "Поле є обов'язковим і не повинно складатися лише з пробілів")
    @Size(min = 2, max = 50, message = "Довжина імені має бути від 2 до 50 символів")
    private String firstName;

    @NotBlank(message = "Поле є обов'язковим і не повинно складатися лише з пробілів")
    @Size(min = 2, max = 50, message = "Довжина імені має бути від 2 до 50 символів")
    private String lastName;

    @NotBlank(message = "Email є обов'язковим")
    @Email(message = "Некоректний формат email адреси")
    @Size(max = 100, message = "Максимальна довжина email не повинна перевищувати 100 символів")
    private String email;

    public VisitorUpdateRequest() {
    }

    public VisitorUpdateRequest(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
