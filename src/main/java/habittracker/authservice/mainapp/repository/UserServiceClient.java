package habittracker.authservice.mainapp.repository;

import habittracker.authservice.mainapp.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "user-service", url = "${user-service.url}")
public interface UserServiceClient {

    @PostMapping("/api/auth/verify")
    UserDto verifyCredentials(
            @RequestParam String username,
            @RequestParam String password);

    @GetMapping("/api/auth/user")
    UserDto getUserByUsername(@RequestParam String username);
}