
package edu.virginia.cs.abetvitae.faculty.service;

import edu.virginia.cs.abetvitae.faculty.dto.FacultyVitaeRequest;
import edu.virginia.cs.abetvitae.faculty.dto.FacultyVitaeResponse;
import edu.virginia.cs.abetvitae.faculty.model.Contribution;
import edu.virginia.cs.abetvitae.faculty.model.ContributionType;
import edu.virginia.cs.abetvitae.faculty.model.Credential;
import edu.virginia.cs.abetvitae.faculty.model.Education;
import edu.virginia.cs.abetvitae.faculty.model.Experience;
import edu.virginia.cs.abetvitae.faculty.model.ExperienceType;
import edu.virginia.cs.abetvitae.faculty.model.ProfessionalDevelopment;
import edu.virginia.cs.abetvitae.faculty.model.Professor;
import edu.virginia.cs.abetvitae.account.model.RoleName;
import edu.virginia.cs.abetvitae.faculty.repository.ContributionRepository;
import edu.virginia.cs.abetvitae.faculty.repository.CredentialRepository;
import edu.virginia.cs.abetvitae.faculty.repository.EducationRepository;
import edu.virginia.cs.abetvitae.faculty.repository.ExperienceRepository;
import edu.virginia.cs.abetvitae.faculty.repository.ProfessionalDevelopmentRepository;
import edu.virginia.cs.abetvitae.faculty.repository.ProfessorRepository;
import edu.virginia.cs.abetvitae.account.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FacultyVitaeService {

    private final ProfessorRepository professorRepository;
    private final EducationRepository educationRepository;
    private final ExperienceRepository experienceRepository;
    private final CredentialRepository credentialRepository;
    private final ProfessionalDevelopmentRepository professionalDevelopmentRepository;
    private final ContributionRepository contributionRepository;

    @Transactional(readOnly = true)
    public FacultyVitaeResponse load(AuthenticatedUser user) {
        Professor professor = getFacultyProfessor(user);
        UUID professorId = professor.getId();

        List<Experience> experiences =
                experienceRepository.findAllByProfessorIdOrderByDisplayOrderAsc(professorId);

        List<Contribution> contributions =
                contributionRepository.findAllByProfessorIdOrderByDisplayOrderAsc(professorId);

        return new FacultyVitaeResponse(
                professor.getDisplayName(),
                educationRepository.findAllByProfessorIdOrderByDisplayOrderAsc(professorId)
                        .stream()
                        .map(this::toEducationResponse)
                        .toList(),
                experiences.stream()
                        .filter(e -> e.getExperienceType() == ExperienceType.ACADEMIC)
                        .map(this::toExperienceResponse)
                        .toList(),
                experiences.stream()
                        .filter(e -> e.getExperienceType() != ExperienceType.ACADEMIC)
                        .map(this::toExperienceResponse)
                        .toList(),
                credentialRepository.findAllByProfessorIdOrderByDisplayOrderAsc(professorId)
                        .stream()
                        .map(this::toCredentialResponse)
                        .toList(),
                professionalDevelopmentRepository
                        .findAllByProfessorIdOrderByDisplayOrderAsc(professorId)
                        .stream()
                        .map(this::toProfessionalDevelopmentResponse)
                        .toList(),
                contributions.stream()
                        .filter(c -> c.getContributionType() == ContributionType.SERVICE)
                        .map(this::toContributionResponse)
                        .toList(),
                contributions.stream()
                        .filter(c -> c.getContributionType()
                                == ContributionType.PUBLICATION_PRESENTATION)
                        .map(this::toContributionResponse)
                        .toList()
        );
    }

    @Transactional
    public FacultyVitaeResponse save(
            AuthenticatedUser user,
            FacultyVitaeRequest request
    ) {
        Professor professor = getFacultyProfessor(user);
        UUID professorId = professor.getId();

        String name = request.name();
        professor.setDisplayNameOverride(
                name == null || name.isBlank() ? null : name.trim()
        );

        educationRepository.deleteAllByProfessorId(professorId);
        experienceRepository.deleteAllByProfessorId(professorId);
        credentialRepository.deleteAllByProfessorId(professorId);
        professionalDevelopmentRepository.deleteAllByProfessorId(professorId);
        contributionRepository.deleteAllByProfessorId(professorId);

        educationRepository.saveAll(request.education().stream()
                .map(e -> Education.create(
                        professor, e.degree(), e.discipline(), e.institution(),
                        e.graduationYear(), e.displayOrder()
                ))
                .toList());

        experienceRepository.saveAll(
                java.util.stream.Stream.concat(
                        request.academicExperience().stream(),
                        request.professionalExperience().stream()
                ).map(e -> Experience.create(
                        professor, e.experienceType(), e.organisation(),
                        e.academicRank(), e.positionTitle(), e.startYear(),
                        e.endYear(), e.isCurrent(), e.employmentType(),
                        e.displayOrder()
                )).toList()
        );

        credentialRepository.saveAll(request.credentials().stream()
                .map(c -> Credential.create(
                        professor, c.credentialType(), c.name(),
                        c.issuingOrganisation(), c.credentialNumber(),
                        c.issueDate(), c.expirationDate(), c.displayOrder()
                ))
                .toList());

        professionalDevelopmentRepository.saveAll(
                request.professionalDevelopment().stream()
                        .map(d -> ProfessionalDevelopment.create(
                                professor, d.activityName(), d.provider(),
                                d.startDate(), d.endDate(), d.description(),
                                d.displayOrder()
                        ))
                        .toList()
        );

        List<Contribution> savedContributions = java.util.stream.Stream.concat(
                request.service().stream()
                        .map(c -> Contribution.create(
                                professor, ContributionType.SERVICE, c.title(),
                                c.citation(), c.venueOrOrganisation(),
                                c.contributionDate(), c.description(),
                                c.displayOrder()
                        )),
                request.publicationsPresentations().stream()
                        .map(c -> Contribution.create(
                                professor, ContributionType.PUBLICATION_PRESENTATION,
                                c.title(), c.citation(), c.venueOrOrganisation(),
                                c.contributionDate(), c.description(),
                                c.displayOrder()
                        ))
        ).toList();

        contributionRepository.saveAll(savedContributions);
        if (!professor.isVitaeStarted() && request.hasEntries()) {
            professorRepository.markVitaeStarted(professorId);
        }

        return load(user);
    }

    private Professor getFacultyProfessor(AuthenticatedUser user) {
        if (user == null || !user.hasRole(RoleName.FACULTY)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return professorRepository.findByUserAccountId(user.accountId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Faculty profile not found"
                ));
    }

    private FacultyVitaeResponse.EducationResponse toEducationResponse(
            Education education
    ) {
        return new FacultyVitaeResponse.EducationResponse(
                education.getId(), education.getDegree(), education.getDiscipline(),
                education.getInstitution(), education.getGraduationYear(),
                education.getDisplayOrder()
        );
    }

    private FacultyVitaeResponse.ExperienceResponse toExperienceResponse(
            Experience experience
    ) {
        return new FacultyVitaeResponse.ExperienceResponse(
                experience.getId(), experience.getExperienceType(),
                experience.getOrganisation(), experience.getAcademicRank(),
                experience.getPositionTitle(), experience.getStartYear(),
                experience.getEndYear(), experience.isCurrent(),
                experience.getEmploymentType(), experience.getDisplayOrder()
        );
    }

    private FacultyVitaeResponse.CredentialResponse toCredentialResponse(
            Credential credential
    ) {
        return new FacultyVitaeResponse.CredentialResponse(
                credential.getId(), credential.getCredentialType(),
                credential.getName(), credential.getIssuingOrganisation(),
                credential.getCredentialNumber(), credential.getIssueDate(),
                credential.getExpirationDate(), credential.getDisplayOrder()
        );
    }

    private FacultyVitaeResponse.ProfessionalDevelopmentResponse
    toProfessionalDevelopmentResponse(ProfessionalDevelopment development) {
        return new FacultyVitaeResponse.ProfessionalDevelopmentResponse(
                development.getId(), development.getActivityName(),
                development.getProvider(), development.getStartDate(),
                development.getEndDate(), development.getDescription(),
                development.getDisplayOrder()
        );
    }

    private FacultyVitaeResponse.ContributionResponse toContributionResponse(
            Contribution contribution
    ) {
        return new FacultyVitaeResponse.ContributionResponse(
                contribution.getId(), contribution.getTitle(),
                contribution.getCitation(), contribution.getVenueOrOrganisation(),
                contribution.getContributionDate(), contribution.getDescription(),
                contribution.getDisplayOrder()
        );
    }
}
