package pe.com.agridron.iam.interfaces.rest;

import pe.com.agridron.iam.application.commandservices.UserCommandService;
import pe.com.agridron.iam.interfaces.rest.resources.AuthenticatedUserResource;
import pe.com.agridron.iam.interfaces.rest.resources.SignInResource;
import pe.com.agridron.iam.interfaces.rest.transform.AuthenticatedUserResourceFromEntityAssembler;
import pe.com.agridron.iam.interfaces.rest.transform.SignInCommandFromResourceAssembler;
import pe.com.agridron.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AuthenticationController
 * <p>
 *     REST controller that handles authentication and security token generation.
 *     Exposes endpoint:
 *     <ul>
 *         <li>POST /api/v1/authentication/sign-in</li>
 *     </ul>
 * </p>
 */
@RestController
@RequestMapping(value = "/api/v1/authentication", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Authentication", description = "Authentication and security token management endpoints")
public class AuthenticationController {
    private final UserCommandService userCommandService;

    public AuthenticationController(UserCommandService userCommandService) {
        this.userCommandService = userCommandService;
    }

    /**
     * Handles the token creation (sign-in) request.
     *
     * @param signInResource the sign-in request body with username and password.
     * @return the authenticated user resource with JWT token.
     */
    @PostMapping("/sign-in")
    @Operation(
        summary = "Create authentication token (Sign-in)",
        description = "Authenticates a user with provided credentials and returns a JWT token for subsequent requests."
    )
    @ApiResponses(value = {
            @ApiResponse(
                responseCode = "200",
                description = "Token generated successfully",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = AuthenticatedUserResource.class)
                )
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Malformed request",
                content = @Content(mediaType = "application/problem+json")
            ),
            @ApiResponse(
                responseCode = "401",
                description = "Invalid username or password",
                content = @Content(mediaType = "application/problem+json")
            )
    })
    public ResponseEntity<?> generateToken(@Valid @RequestBody SignInResource signInResource) {
        var signInCommand = SignInCommandFromResourceAssembler.toCommandFromResource(signInResource);
        var result = userCommandService.handle(signInCommand);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                auth -> AuthenticatedUserResourceFromEntityAssembler.toResourceFromEntity(
                        auth.getLeft(),
                        auth.getRight()),
                HttpStatus.OK
        );
    }
}
