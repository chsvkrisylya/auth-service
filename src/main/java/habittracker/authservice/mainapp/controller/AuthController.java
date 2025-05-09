package habittracker.authservice.mainapp.controller;

import habittracker.authservice.mainapp.dto.JwtValidationResponse;
import habittracker.authservice.mainapp.entity.JwtRequest;
import habittracker.authservice.mainapp.entity.JwtResponse;
import habittracker.authservice.mainapp.entity.RefreshJwtRequest;
import habittracker.authservice.mainapp.entity.Role;
import habittracker.authservice.mainapp.service.AuthService;
import habittracker.authservice.mainapp.service.JwtProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.security.auth.message.AuthException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    private final JwtProvider jwtProvider;

    @PostMapping("login")
    public ResponseEntity<JwtResponse> login(@RequestBody JwtRequest authRequest) throws AuthException {
        final JwtResponse token = authService.login(authRequest);
        return ResponseEntity.ok(token);
    }

    @PostMapping("token")
    public ResponseEntity<JwtResponse> getNewAccessToken(@RequestBody RefreshJwtRequest request) throws AuthException {
        final JwtResponse token = authService.getAccessToken(request.getRefreshToken());
        return ResponseEntity.ok(token);
    }

    @PostMapping("refresh")
    public ResponseEntity<JwtResponse> getNewRefreshToken(@RequestBody RefreshJwtRequest request) throws AuthException {
        final JwtResponse token = authService.getRefreshToken(request.getRefreshToken());
        return ResponseEntity.ok(token);
    }

    @PostMapping("/validate")
    public ResponseEntity<JwtValidationResponse> validateToken(
            @RequestHeader("Authorization") String authHeader) {

        try {
            String token = authHeader.replace("Bearer ", "");
            Claims claims = jwtProvider.getAccessClaims(token);

            // Преобразуем список названий ролей в Set<Role>
            List<String> roleNames = claims.get("roles", List.class);
            Set<Role> roles = new HashSet<>();

            if (roleNames != null) {
                for (String roleName : roleNames) {
                    roles.add(Role.fromString(roleName));
                }
            }

            return ResponseEntity.ok(new JwtValidationResponse(
                    true,
                    claims.getSubject(),
                    roles
            ));
        } catch (JwtException e) {
            log.error("Token validation failed", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
