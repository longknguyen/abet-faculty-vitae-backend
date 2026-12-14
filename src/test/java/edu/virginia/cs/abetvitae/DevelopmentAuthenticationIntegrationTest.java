package edu.virginia.cs.abetvitae;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class DevelopmentAuthenticationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void tracksProfileConfirmationAndSavedVitaeWorkSeparately() throws Exception {
        jdbcTemplate.update("""
                INSERT INTO professor (id, given_name, middle_name, family_name, email)
                VALUES ('00000000-0000-4000-8000-000000000001', 'Alexandra', 'Marie',
                        'Developer', 'faculty.dev@virginia.edu')
                """);
        mockMvc.perform(get("/api/home"))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("XSRF-TOKEN"))
                .andExpect(jsonPath("$.currentUser.displayName").value("Faculty Developer"))
                .andExpect(jsonPath("$.currentUser.surname").value("Developer"))
                .andExpect(jsonPath("$.currentUser.roles[0]").value("FACULTY"))
                .andExpect(jsonPath("$.onboardingNeeded").value(true))
                .andExpect(jsonPath("$.currentUser.facultyName.middleName").value("Marie"));

        mockMvc.perform(post("/api/faculty/onboarding").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"givenName":"Alexandra","middleName":"Marie","familyName":"Developer",
                                 "displayName":"Confirmed Developer","applyNameChanges":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.professorId").value("00000000-0000-4000-8000-000000000001"))
                .andExpect(jsonPath("$.displayName").value("Confirmed Developer"));

        mockMvc.perform(put("/api/faculty/onboarding").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"givenName":"Alex","middleName":"Lee","familyName":"Developer","suffix":"Jr."}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Alex Lee Developer Jr."));

        mockMvc.perform(get("/api/home"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.onboardingNeeded").value(false))
                .andExpect(jsonPath("$.vitaeStarted").value(false))
                .andExpect(jsonPath("$.currentUser.facultyName.givenName").value("Alex"))
                .andExpect(jsonPath("$.currentUser.facultyName.middleName").value("Lee"))
                .andExpect(jsonPath("$.currentUser.facultyName.familyName").value("Developer"))
                .andExpect(jsonPath("$.currentUser.facultyName.suffix").value("Jr."));

        mockMvc.perform(put("/api/faculty/vitae").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Alex Lee Developer Jr.","education":[],"academicExperience":[],
                                 "professionalExperience":[],"credentials":[],"professionalDevelopment":[],
                                 "service":[],"publicationsPresentations":[]}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/home"))
                .andExpect(jsonPath("$.vitaeStarted").value(false));

        mockMvc.perform(put("/api/faculty/vitae").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Alex Lee Developer Jr.","education":[],"academicExperience":[],
                                 "professionalExperience":[],"credentials":[],"professionalDevelopment":[],
                                 "service":[{"title":"Curriculum Committee","displayOrder":0}],
                                 "publicationsPresentations":[]}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/home"))
                .andExpect(jsonPath("$.vitaeStarted").value(true));
    }
}
