
package edu.virginia.cs.abetvitae.faculty.dto;

import edu.virginia.cs.abetvitae.faculty.model.CredentialType;
import edu.virginia.cs.abetvitae.faculty.model.EmploymentType;
import edu.virginia.cs.abetvitae.faculty.model.ExperienceType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record FacultyVitaeRequest(
        @Size(max = 255) String name,

        @NotNull @Valid List<EducationRequest> education,
        @NotNull @Valid List<ExperienceRequest> academicExperience,
        @NotNull @Valid List<ExperienceRequest> professionalExperience,
        @NotNull @Valid List<CredentialRequest> credentials,
        @NotNull @Valid List<ProfessionalDevelopmentRequest> professionalDevelopment,
        @NotNull @Valid List<ContributionRequest> service,
        @NotNull @Valid List<ContributionRequest> publicationsPresentations
) {
    public FacultyVitaeRequest {
        education = List.copyOf(education);
        academicExperience = List.copyOf(academicExperience);
        professionalExperience = List.copyOf(professionalExperience);
        credentials = List.copyOf(credentials);
        professionalDevelopment = List.copyOf(professionalDevelopment);
        service = List.copyOf(service);
        publicationsPresentations = List.copyOf(publicationsPresentations);
    }

    public boolean hasEntries() {
        return !education.isEmpty() || !academicExperience.isEmpty() || !professionalExperience.isEmpty()
                || !credentials.isEmpty() || !professionalDevelopment.isEmpty()
                || !service.isEmpty() || !publicationsPresentations.isEmpty();
    }

    public record EducationRequest(
            @NotBlank @Size(max = 150) String degree,
            @NotBlank @Size(max = 200) String discipline,
            @NotBlank @Size(max = 250) String institution,
            Integer graduationYear,
            int displayOrder
    ) {
    }

    public record ExperienceRequest(
            @NotNull ExperienceType experienceType,
            @NotBlank @Size(max = 255) String organisation,
            @Size(max = 100) String academicRank,
            @NotBlank @Size(max = 200) String positionTitle,
            @NotNull Integer startYear,
            Integer endYear,
            boolean isCurrent,
            @NotNull EmploymentType employmentType,
            int displayOrder
    ) {
    }

    public record CredentialRequest(
            @NotNull CredentialType credentialType,
            @NotBlank @Size(max = 255) String name,
            @Size(max = 100) String issuingOrganisation,
            @Size(max = 200) String credentialNumber,
            LocalDate issueDate,
            LocalDate expirationDate,
            int displayOrder
    ) {
    }

    public record ProfessionalDevelopmentRequest(
            @NotBlank @Size(max = 255) String activityName,
            @Size(max = 255) String provider,
            LocalDate startDate,
            LocalDate endDate,
            String description,
            int displayOrder
    ) {
    }

    public record ContributionRequest(
            @NotBlank @Size(max = 255) String title,
            String citation,
            @Size(max = 100) String venueOrOrganisation,
            LocalDate contributionDate,
            String description,
            int displayOrder
    ) {
    }
}
