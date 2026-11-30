
package edu.virginia.cs.abetvitae.faculty.repository;

import edu.virginia.cs.abetvitae.faculty.model.Credential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CredentialRepository extends JpaRepository<Credential, UUID> {

    List<Credential> findAllByProfessorIdOrderByDisplayOrderAsc(UUID professorId);
    void deleteAllByProfessorId(UUID professorId);
}
