package habittracker.authservice.mainapp.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RefreshJwtRequest {

    private String refreshToken;

    public RefreshJwtRequest(String validRefreshToken) {
        this.refreshToken = validRefreshToken;
    }
}
