package pe.com.agridron.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Resource received to authenticate an existing user.
 */
@Schema(
    name = "SignInRequest",
    description = "User sign-in request with credentials",
    example = "{\"username\": \"juan.perez\", \"password\": \"SecurePass123!\"}"
)
public record SignInResource(
    @Schema(
        description = "Username",
        example = "juan.perez",
        minLength = 3,
        maxLength = 50
    )
    @NotBlank(message = "is required")
    String username,

    @Schema(
        description = "User password",
        example = "SecurePass123!",
        minLength = 8,
        maxLength = 255
    )
    @NotBlank(message = "is required")
    String password
) {
}
