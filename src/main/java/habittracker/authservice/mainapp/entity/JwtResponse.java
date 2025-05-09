package habittracker.authservice.mainapp.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JwtResponse {

    private static final String TYPE = "Bearer";
    private String accessToken;
    private String refreshToken;
}
