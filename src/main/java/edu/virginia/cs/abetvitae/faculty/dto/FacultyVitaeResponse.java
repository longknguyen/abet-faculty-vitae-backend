
package edu.virginia.cs.abetvitae.faculty.dto;

import edu.virginia.cs.abetvitae.faculty.model.CredentialType;
import edu.virginia.cs.abetvitae.faculty.model.EmploymentType;
import edu.virginia.cs.abetvitae.faculty.model.ExperienceType;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record FacultyVitaeResponse(
        String name,

        List<EducationResponse> education,
        List<ExperienceResponse> academicExperience,
        List<ExperienceResponse> professionalExperience,
        List<CredentialResponse> credentials,
        List<ProfessionalDevelopmentResponse> professionalDevelopment,
        List<ContributionResponse> service,
        List<ContributionResponse> publicationsPresentations
) {
    public FacultyVitaeResponse {
        education = List.copyOf(education);
        academicExperience = List.copyOf(academicExperience);
        professionalExperience = List.copyOf(professionalExperience);
        credentials = List.copyOf(credentials);
        professionalDevelopment = List.copyOf(professionalDevelopment);
        service = List.copyOf(service);
        publicationsPresentations = List.copyOf(publicationsPresentations);
    }

    public record EducationResponse(
            UUID id,
            String degree,
            String discipline,
            String institution,
            Integer graduationYear,
            int displayOrder
    ) {
    }

    public record ExperienceResponse(
            UUID id,
            ExperienceType experienceType,
            String organisation,
            String academicRank,
            String positionTitle,
            Integer startYear,
            Integer endYear,
            boolean isCurrent,
            EmploymentType employmentType,
            int displayOrder
    ) {
    }

    public record CredentialResponse(
            UUID id,
            CredentialType credentialType,
            String name,
            String issuingOrganisation,
            String credentialNumber,
            LocalDate issueDate,
            LocalDate expirationDate,
            int displayOrder
    ) {
    }

    public record ProfessionalDevelopmentResponse(
            UUID id,
            String activityName,
            String provider,
            LocalDate startDate,
            LocalDate endDate,
            String description,
            int displayOrder
    ) {
    }

    public record ContributionResponse(
            UUID id,
            String title,
            String citation,
            String venueOrOrganisation,
            LocalDate contributionDate,
            String description,
            int displayOrder
    ) {
    }
}
