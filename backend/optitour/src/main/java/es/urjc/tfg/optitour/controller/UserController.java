package es.urjc.tfg.optitour.controller;

import java.io.IOException;
import java.net.URI;
import java.security.Principal;
import java.sql.SQLException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentRequest;
import static org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentContextPath;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import es.urjc.tfg.optitour.DTO.BannedStatsDTO;
import es.urjc.tfg.optitour.DTO.CreatedDatesDTO;
import es.urjc.tfg.optitour.DTO.ImageDTO;
import es.urjc.tfg.optitour.DTO.PasswordDTO;
import es.urjc.tfg.optitour.DTO.PasswordEditDTO;
import es.urjc.tfg.optitour.DTO.UserCreateDTO;
import es.urjc.tfg.optitour.DTO.UserDTO;
import es.urjc.tfg.optitour.DTO.UserEditDTO;
import es.urjc.tfg.optitour.mapper.ImageMapper;
import es.urjc.tfg.optitour.mapper.PasswordMapper;
import es.urjc.tfg.optitour.mapper.UserMapper;
import es.urjc.tfg.optitour.model.Image;
import es.urjc.tfg.optitour.model.User;
import es.urjc.tfg.optitour.security.jwt.UserLoginService;
import es.urjc.tfg.optitour.service.ImageService;
import es.urjc.tfg.optitour.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/v1/user")
@Tag(name = "Users", description = "Endpoints for user registration, profile management, administration, and statistics")
public class UserController {

    private final UserService userService;

    private final UserMapper mapper;

    private final ImageService imageService;

    private final ImageMapper imageMapper;

    private final PasswordMapper passwordMapper;

    private final UserLoginService userLoginService;

    public UserController(UserService userService, PasswordEncoder encoder, UserMapper mapper,
            ImageService imageService, ImageMapper imageMapper, PasswordMapper passwordMapper,
            UserLoginService userLoginService) {
        this.userService = userService;
        this.mapper = mapper;
        this.imageService = imageService;
        this.imageMapper = imageMapper;
        this.passwordMapper = passwordMapper;
        this.userLoginService = userLoginService;
    }

    @Operation(summary = "Download user profile image", description = "Retrieves the profile image of a user by their ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profile image retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "User not found or user has no profile image", content = @Content)
    })
    @GetMapping("/{id}/image")
    public ResponseEntity<Object> downloadImage(
            @Parameter(description = "ID of the user whose profile image is to be retrieved") @PathVariable long id)
            throws SQLException {
        byte[] image = userService.getProfileImage(id);

        if (image != null) {
            return ResponseEntity
                    .ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(image);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Register a new user", description = "Creates a new user account with the USER role.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data, email already in use, or username already in use", content = @Content)
    })
    @PostMapping("/")
    public ResponseEntity<UserDTO> signupUser(
            @Valid @RequestBody UserCreateDTO newUserDTO) {
        User newUser = userService.signupUser(newUserDTO, "USER");
        UserDTO responseDTO = mapper.toDTO(newUser);
        URI location = fromCurrentRequest().path("/{id}").buildAndExpand(newUser.getId()).toUri();
        return ResponseEntity.created(location).body(responseDTO);
    }

    @Operation(summary = "Register a new admin", description = "Creates a new user account with both USER and ADMIN roles.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Admin registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data, email already in use, or username already in use", content = @Content)
    })
    @PostMapping("/admin")
    public ResponseEntity<UserDTO> signupAdmin(@Valid @RequestBody UserCreateDTO newAdminDTO) {
        User newAdmin = userService.signupUser(newAdminDTO, "USER", "ADMIN");
        UserDTO responseDTO = mapper.toDTO(newAdmin);
        URI location = fromCurrentContextPath().path("/api/v1/user/{id}").buildAndExpand(newAdmin.getId()).toUri();
        return ResponseEntity.created(location).body(responseDTO);
    }

    @Operation(summary = "Upload user profile image", description = "Uploads and sets a profile image for the specified user. Users can update their own image; admins can update any user's image.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Profile image uploaded successfully"),
            @ApiResponse(responseCode = "400", description = "Image file is empty", content = @Content),
            @ApiResponse(responseCode = "403", description = "User not logged in or lacks permission to modify this user's image", content = @Content),
            @ApiResponse(responseCode = "404", description = "Target user or logged-in user not found", content = @Content)
    })
    @PostMapping("/{id}/image")
    public ResponseEntity<ImageDTO> uploadImage(
            @Parameter(description = "ID of the user to update the profile image for") @PathVariable long id,
            @Parameter(description = "Profile image file to upload") @RequestParam("file") MultipartFile imageFile,
            HttpServletRequest request) throws IOException {
        if (imageFile.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El archivo de la imagen no puede estar vacío");

        Principal principal = request.getUserPrincipal();

        if (principal == null)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Se necesita iniciar sesión para modificar la foto de perfil.");

        String loggedEmail = principal.getName();
        Image image = imageService.createImage(imageFile.getInputStream());
        userService.addImageToUser(id, image, loggedEmail);

        URI location = fromCurrentRequest().build().toUri();

        return ResponseEntity.created(location).body(imageMapper.toDTO(image));
    }

    @Operation(summary = "Get paged users", description = "Retrieves a paginated list of all registered users.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Paged list of users retrieved successfully")
    })
    @GetMapping("/")
    public Page<UserDTO> getUsers(
            @Parameter(description = "Pagination and sorting parameters") @PageableDefault(sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return userService.getPagedUsers(pageable).map(mapper::toDTO);
    }

    @Operation(summary = "Ban or unban a user", description = "Toggles the banned status of a non-admin user by their ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User ban status updated successfully"),
            @ApiResponse(responseCode = "403", description = "Cannot ban an administrator account", content = @Content),
            @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    })
    @PutMapping("/{id}/ban")
    public UserDTO banUser(@Parameter(description = "ID of the user to ban or unban") @PathVariable long id) {
        return mapper.toDTO(userService.changeIsUserBanned(id));
    }

    @Operation(summary = "Get user by ID", description = "Retrieves a user's details by their ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    })
    @GetMapping("/{id}")
    public UserDTO getUser(@Parameter(description = "ID of the user to retrieve") @PathVariable long id) {
        return mapper.toDTO(userService.getUserById(id));
    }

    @Operation(summary = "Delete logged-in user", description = "Deletes the currently authenticated user's account after verifying their password.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User account deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Incorrect password or cannot delete the only remaining admin account", content = @Content),
            @ApiResponse(responseCode = "404", description = "Logged-in user not found", content = @Content)
    })
    @DeleteMapping("/")
    public UserDTO deleteUser(@RequestBody PasswordDTO password, HttpServletRequest request) {
        String loggedEmail = request.getUserPrincipal().getName();
        return mapper.toDTO(userService.deleteUserById(loggedEmail, passwordMapper.toDomain(password)));
    }

    @Operation(summary = "Edit logged-in user", description = "Updates the profile details of the currently authenticated user and renews tokens if the email changes.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User profile updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data, email already in use, or username already in use", content = @Content),
            @ApiResponse(responseCode = "404", description = "Logged-in user not found", content = @Content)
    })
    @PutMapping("/")
    public UserDTO editUser(@Valid @RequestBody UserEditDTO editedUser, HttpServletRequest request,
            HttpServletResponse response) {
        String loggedEmail = request.getUserPrincipal().getName();
        User updatedUser = userService.editLoggedUser(loggedEmail, editedUser);
        if (!updatedUser.getEmail().equals(loggedEmail)) {
            userLoginService.renewTokens(response, updatedUser.getEmail());
        }
        return mapper.toDTO(updatedUser);
    }

    @Operation(summary = "Edit logged-in user password", description = "Changes the password of the currently authenticated user after verifying their old password.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Password updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid password format", content = @Content),
            @ApiResponse(responseCode = "403", description = "Old password is incorrect", content = @Content),
            @ApiResponse(responseCode = "404", description = "Logged-in user not found", content = @Content)
    })
    @PutMapping("/password")
    public PasswordDTO editPassword(@Valid @RequestBody PasswordEditDTO body, HttpServletRequest request) {
        String loggedEmail = request.getUserPrincipal().getName();
        return passwordMapper.toDTO(userService.editLoggedPassword(loggedEmail, body));
    }

    @Operation(summary = "Get user registration dates", description = "Retrieves the list of registration timestamps for all users.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User registration dates retrieved successfully")
    })
    @GetMapping("/date")
    public CreatedDatesDTO getUserChartData() {
        return new CreatedDatesDTO(userService.getUsersDates());
    }

    @Operation(summary = "Get user ban statistics", description = "Retrieves the banned status values for all users.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User ban statistics retrieved successfully")
    })
    @GetMapping("/banned")
    public BannedStatsDTO getBannedChartData() {
        return new BannedStatsDTO(userService.getAllBannedValues());
    }
}