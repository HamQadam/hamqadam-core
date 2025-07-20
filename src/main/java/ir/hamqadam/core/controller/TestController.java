package ir.hamqadam.core.controller;


import lombok.AllArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1/public")
@AllArgsConstructor
public class TestController {

    private final Environment environment;

    @GetMapping("/get-env")
    public ResponseEntity<String> getEnv() {
        String[] activeProfiles = environment.getActiveProfiles();

        // Handle the case where no profile is active
        if (activeProfiles.length == 0) {
            return ResponseEntity.ok("default");
        }

        // Return the first active profile (most common scenario)
        // Or join them if multiple could be active: String.join(",", activeProfiles)
        String activeProfile = activeProfiles[0];
        return ResponseEntity.ok(activeProfile);
    }
}
