package habittracker.authservice.mainapp.entity;

import lombok.Data;

@Data
public class RefreshJwtRequest {

    private String refreshToken;
}
