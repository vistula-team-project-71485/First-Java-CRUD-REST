package pl.vistula.crud.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /api/info - basic information about the application.
 * No authentication is configured in this project, so the endpoint is public.
 */
@RestController
@RequestMapping("/api")
public class InfoController {

    /** Record = immutable data class; Jackson turns its fields into JSON properties. */
    public record AppInfo(String studentId, String applicationName, String version) {
    }

    private final AppInfo info;

    // Values are read from src/main/resources/application.properties
    public InfoController(@Value("${app.student-id}") String studentId,
                          @Value("${spring.application.name}") String applicationName,
                          @Value("${app.version}") String version) {
        this.info = new AppInfo(studentId, applicationName, version);
    }

    @GetMapping("/info")
    public AppInfo getInfo() {
        return info;
    }
}
