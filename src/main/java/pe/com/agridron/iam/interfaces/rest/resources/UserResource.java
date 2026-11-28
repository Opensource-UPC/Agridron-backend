package pe.com.agridron.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * Resource representing an IAM user returned by the REST API.
 */
@Schema(
    name = "UserResponse",
    description = "User information response",
    example = "{\"id\": 1, \"username\": \"juan.perez\", "
            + "\"email\": \"juan.perez@agridron.pe\", \"roles\": [\"ROLE_FARMER\"]}"
)
public record UserResource(
    @Schema(description = "User unique identifier", example = "1")
    Long id,

    @Schema(description = "User username", example = "john.doe")
    String username,

    @Schema(description = "User email address", example = "juan.perez@agridron.pe")
    String email,

    @Schema(description = "User assigned roles", example = "[\"ROLE_FARMER\"]")
    List<String> roles
) {
}
