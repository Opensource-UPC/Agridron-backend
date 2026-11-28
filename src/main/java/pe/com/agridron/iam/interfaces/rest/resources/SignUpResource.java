package pe.com.agridron.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Resource received to register a new IAM user.
 */
@Schema(
    name = "SignUpRequest",
    description = "User sign-up request with credentials and roles",
    example = "{\"username\": \"juan.perez\", \"email\": \"juan.perez@agridron.pe\", "
            + "\"password\": \"SecurePass123!\", \"roles\": [\"ROLE_FARMER\"]}"
)
public record SignUpResource(
    @Schema(
        description = "Desired username",
        example = "juan.perez",
        minLength = 3,
        maxLength = 50
    )
    @NotBlank(message = "is required")
    @Size(min = 3, max = 50, message = "must have between 3 and 50 characters")
    String username,

    @Schema(
        description = "User email address",
        example = "juan.perez@agridron.pe",
        maxLength = 120
    )
    @NotBlank(message = "is required")
    @Email(message = "must be a valid email address")
    @Size(max = 120, message = "must have at most 120 characters")
    String email,

    @Schema(
        description = "User password (minimum 8 characters)",
        example = "SecurePass123!",
        minLength = 8,
        maxLength = 255
    )
    @NotBlank(message = "is required")
    @Size(min = 8, max = 255, message = "must have between 8 and 255 characters")
    String password,

    @Schema(
        description = "Roles to assign to the user",
        example = "[\"ROLE_FARMER\"]"
    )
    @NotEmpty(message = "must contain at least one role")
    List<@Pattern(regexp = "ROLE_FARMER|ROLE_OPERATOR", message = "must be ROLE_FARMER or ROLE_OPERATOR") String> roles
) {
}
