package mxrlin.galerio.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import mxrlin.galerio.objects.LoginRequest;
import mxrlin.galerio.objects.TokenResponse;
import mxrlin.galerio.objects.User;
import mxrlin.galerio.objects.UserDto;
import mxrlin.galerio.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private final AuthenticationManager authManager;
    private final UserService userService;

    public AuthController(AuthenticationManager authManager, UserService userService) {
        this.authManager = authManager;
        this.userService = userService;
    }

    @Value("${server.https:false}")
    private boolean https;

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request, HttpServletResponse response) {
        logger.info("LoginRequest: " + request.toString());
        try{
            Authentication authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );

            String token = userService.getJwtUtil().generateToken(authentication.getName());

            Cookie cookie = new Cookie("jwt", token);
            cookie.setHttpOnly(true);
            cookie.setSecure(https);
            cookie.setPath("/");
            cookie.setMaxAge(24 * 60 * 60);
            response.addCookie(cookie);

            return ResponseEntity.ok(new TokenResponse(token));
        }catch (Exception e){
            logger.error("Failed login with " + request.toString());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("jwt", null);
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // auf true setzen, wenn HTTPS verwendet wird
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/create")
    public ResponseEntity<User> create(@RequestBody User user){
        boolean success = userService.createUser(user);
        if(!success) return ResponseEntity.internalServerError().build();
        return ResponseEntity.ok(user);
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> me(@CookieValue(name = "jwt", required = false) String token){
        if (token == null || !userService.getJwtUtil().validateToken(token)) {
            return ResponseEntity.status(401).build();
        }

        String username = userService.getJwtUtil().extractUsername(token);
        User user = userService.getUser(username);
        if (user == null) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(new UserDto(user.username(), user.roles()));
    }

}
