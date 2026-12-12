package vn.iotstar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginDTO {
    @NotBlank(message = "Username hoặc email không được để trống")
    private String username;

    @NotBlank(message = "Password không được để trống")
    @Size(min = 6, max = 100)
    private String password;
}
