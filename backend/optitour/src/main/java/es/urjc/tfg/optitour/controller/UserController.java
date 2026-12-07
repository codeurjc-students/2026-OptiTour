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
@RequestMapping("/user")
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

    @GetMapping("/{id}/image")
    public ResponseEntity<Object> downloadImage(
            @PathVariable long id) throws SQLException {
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

    @PostMapping("/")
    public ResponseEntity<UserDTO> signupUser(
            @Valid @RequestBody UserCreateDTO newUserDTO) {
        User newUser = userService.signupUser(newUserDTO, "USER");
        UserDTO responseDTO = mapper.toDTO(newUser);
        URI location = fromCurrentRequest().path("/{id}").buildAndExpand(newUser.getId()).toUri();
        return ResponseEntity.created(location).body(responseDTO);
    }

    @PostMapping("/admin")
    public ResponseEntity<UserDTO> signupAdmin(@Valid @RequestBody UserCreateDTO newAdminDTO) {
        User newAdmin = userService.signupUser(newAdminDTO, "USER", "ADMIN");
        UserDTO responseDTO = mapper.toDTO(newAdmin);
        URI location = fromCurrentContextPath().path("/user/{id}").buildAndExpand(newAdmin.getId()).toUri();
        return ResponseEntity.created(location).body(responseDTO);
    }

    @PostMapping("/{id}/image")
    public ResponseEntity<ImageDTO> uploadImage(
            @PathVariable long id,
            @RequestParam("file") MultipartFile imageFile,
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

        URI location = fromCurrentRequest().path("/api/v1/image/{id}").buildAndExpand(image.getId()).toUri();

        return ResponseEntity.created(location).body(imageMapper.toDTO(image));
    }

    @GetMapping("/")
    public Page<UserDTO> getUsers(@PageableDefault(sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return userService.getPagedUsers(pageable).map(mapper::toDTO);
    }

    @PutMapping("/{id}/ban")
    public UserDTO banUser(@PathVariable long id) {
        return mapper.toDTO(userService.changeIsUserBanned(id));
    }

    @GetMapping("/{id}")
    public UserDTO getUser(@PathVariable long id) {
        return mapper.toDTO(userService.getUserById(id));
    }

    @DeleteMapping("/")
    public UserDTO deleteUser(@RequestBody PasswordDTO password, HttpServletRequest request) {
        String loggedEmail = request.getUserPrincipal().getName();
        return mapper.toDTO(userService.deleteUserById(loggedEmail, passwordMapper.toDomain(password)));
    }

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

    @PutMapping("/password")
    public PasswordDTO editPassword(@Valid @RequestBody PasswordEditDTO body, HttpServletRequest request) {
        String loggedEmail = request.getUserPrincipal().getName();
        return passwordMapper.toDTO(userService.editLoggedPassword(loggedEmail, body));
    }

    @GetMapping("/date")
    public CreatedDatesDTO getUserChartData() {
        return new CreatedDatesDTO(userService.getUsersDates());
    }

    @GetMapping("/banned")
    public BannedStatsDTO getBannedChartData() {
        return new BannedStatsDTO(userService.getAllBannedValues());
    }
}