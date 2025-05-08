package habittracker.authservice.mainapp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import habittracker.authservice.mainapp.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class JwtValidationResponse {
    private boolean isValid;
    private String username;
    private Set<Role> roles;
}