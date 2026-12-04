
package edu.virginia.cs.abetvitae.faculty.controller;

import edu.virginia.cs.abetvitae.account.security.AuthenticatedUser;
import edu.virginia.cs.abetvitae.account.security.AuthenticatedUserService;
import edu.virginia.cs.abetvitae.faculty.dto.FacultyVitaeRequest;
import edu.virginia.cs.abetvitae.faculty.dto.FacultyVitaeResponse;
import edu.virginia.cs.abetvitae.faculty.service.FacultyVitaeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/faculty/vitae")
@RequiredArgsConstructor
public class FacultyVitaeController {

    private final AuthenticatedUserService authenticatedUserService;
    private final FacultyVitaeService facultyVitaeService;

    @GetMapping
    public FacultyVitaeResponse load(Authentication authentication) {
        AuthenticatedUser user =
                authenticatedUserService.requireUser(authentication);

        return facultyVitaeService.load(user);
    }

    @PutMapping
    public FacultyVitaeResponse save(
            Authentication authentication,
            @Valid @RequestBody FacultyVitaeRequest request
    ) {
        AuthenticatedUser user =
                authenticatedUserService.requireUser(authentication);

        return facultyVitaeService.save(user, request);
    }
}
