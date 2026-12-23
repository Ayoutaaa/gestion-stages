package tn.iit.stages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.entity.Compte;
import tn.iit.stages.entity.Role;

public interface CompteRepository extends JpaRepository<Compte, Long> {

    Optional<Compte> findByEmail(String email);

    Optional<Compte> findByRoleAndPersonneId(Role role, Long personneId);

    List<Compte> findByRole(Role role);

    boolean existsByRole(Role role);
}
