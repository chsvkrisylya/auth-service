package habittracker.authservice.mainapp.entity;

import lombok.Data;

@Data
public class JwtRequest {
    private String username;
    private String password;
}
