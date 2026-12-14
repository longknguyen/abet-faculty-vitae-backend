package edu.virginia.cs.abetvitae.faculty.repository;

import edu.virginia.cs.abetvitae.faculty.model.Professor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProfessorRepository extends JpaRepository<Professor, UUID> {

    Optional<Professor> findByUserAccountId(UUID userAccountId);

    List<Professor> findAllByOrderByFamilyNameAscGivenNameAsc();

    List<Professor> findAllByEmailIgnoreCase(String email);

    @Modifying
    @Query(value = """
            UPDATE professor SET vitae_started = TRUE
            WHERE id = :id AND vitae_started = FALSE
            """, nativeQuery = true)
    void markVitaeStarted(@Param("id") UUID professorId);
}
