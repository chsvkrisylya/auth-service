package habittracker.authservice.actuator.dto;

import habittracker.authservice.actuator.entity.MainInfo;
import habittracker.authservice.actuator.entity.Metrics;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceInfoResponse {
    private MainInfo mainInfo;
    private Metrics metrics;
}
