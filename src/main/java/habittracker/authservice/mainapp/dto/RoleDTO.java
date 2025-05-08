package habittracker.authservice.mainapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoleDTO {
    private Long id;
    private String name;

    @Override
    public String toString() {
        return String.format("Role(id=%d, name=%s, authority=ROLE_%s)",
                id, name, name);
    }
}
