package com.payment.payment_service.model.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class UserRequest {
    @NotBlank(message = "First name required") private String firstName;
    @NotBlank(message = "Last name required") private String lastName;
    @NotBlank @Email(message = "Invalid email") private String email;
    private String phone;
    @NotBlank(message = "Address required") private String address;
}