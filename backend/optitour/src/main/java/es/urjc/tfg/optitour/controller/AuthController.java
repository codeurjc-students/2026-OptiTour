package es.urjc.tfg.optitour.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import es.urjc.tfg.optitour.DTO.UserDTO;
import es.urjc.tfg.optitour.mapper.UserMapper;
import es.urjc.tfg.optitour.model.User;
import es.urjc.tfg.optitour.security.jwt.AuthResponse;
import es.urjc.tfg.optitour.security.jwt.LoginRequest;
import es.urjc.tfg.optitour.security.jwt.UserLoginService;
import es.urjc.tfg.optitour.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import es.urjc.tfg.optitour.security.jwt.AuthResponse.Status;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Endpoints for user authentication, token refresh, logout, and session status")
public class AuthController {

    private final UserLoginService userLoginService;

    private final UserService userService;

    private final UserMapper userMapper;

    public AuthController(UserLoginService userLoginService, UserService userService, UserMapper userMapper) {
        this.userLoginService = userLoginService;
        this.userService = userService;
        this.userMapper = userMapper;

    }

    @Operation(summary = "Log in user", description = "Authenticates a user with email and password and sets HttpOnly authentication cookies.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Authentication successful"),
            @ApiResponse(responseCode = "400", description = "Invalid login request payload", content = @Content),
            @ApiResponse(responseCode = "401", description = "Invalid credentials or blocked account", content = @Content)
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Validated @RequestBody LoginRequest loginRequest,
            HttpServletResponse response) {
        return userLoginService.login(response, loginRequest);
    }

    @Operation(summary = "Refresh authentication token", description = "Generates a new access token cookie using the RefreshToken cookie.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
            @ApiResponse(responseCode = "401", description = "Missing, invalid, or expired refresh token", content = @Content)
    })
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(
            @Parameter(description = "Refresh token stored in HttpOnly cookie") @CookieValue(name = "RefreshToken", required = false) String refreshToken,
            HttpServletResponse response) {
        return userLoginService.refresh(response, refreshToken);
    }

    @Operation(summary = "Log out user", description = "Logs out the current user and clears the authentication cookies.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logout successful")
    })
    @PostMapping("/logout")
    public ResponseEntity<AuthResponse> logout(HttpServletResponse response) {
        return ResponseEntity.ok(new AuthResponse(Status.SUCCESS, userLoginService.logout(response)));
    }

    @Operation(summary = "Get logged-in user", description = "Retrieves the profile information of the currently authenticated user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logged-in user retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "No user is currently logged in", content = @Content),
            @ApiResponse(responseCode = "404", description = "Authenticated user not found in database", content = @Content)
    })
    @GetMapping("/logged")
    public UserDTO getUserDTO(HttpServletRequest request) {

        Principal principal = request.getUserPrincipal();

        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "No hay ningún usuario logueado");
        }

        String userEmail = principal.getName();
        User user = userService.getUserByEmail(userEmail);

        return userMapper.toDTO(user);
    }

}