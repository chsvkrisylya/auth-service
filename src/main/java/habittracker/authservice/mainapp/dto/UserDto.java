package habittracker.authservice.mainapp.dto;

import java.util.Set;

public record UserDto(
        String username,
        Set<String> roles) {

}
