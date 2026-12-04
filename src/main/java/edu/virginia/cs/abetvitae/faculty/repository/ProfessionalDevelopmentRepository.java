
package edu.virginia.cs.abetvitae.faculty.repository;

import edu.virginia.cs.abetvitae.faculty.model.ProfessionalDevelopment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProfessionalDevelopmentRepository
        extends JpaRepository<ProfessionalDevelopment, UUID> {

    List<ProfessionalDevelopment> findAllByProfessorIdOrderByDisplayOrderAsc(
            UUID professorId);

    void deleteAllByProfessorId(UUID professorId);
}
