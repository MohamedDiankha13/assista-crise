package com.mycompany.assista.repository;

import com.mycompany.assista.domain.ProfilUtilisateur;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ProfilUtilisateur entity.
 */
@Repository
public interface ProfilUtilisateurRepository extends JpaRepository<ProfilUtilisateur, Long> {
    default Optional<ProfilUtilisateur> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<ProfilUtilisateur> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<ProfilUtilisateur> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select profilUtilisateur from ProfilUtilisateur profilUtilisateur left join fetch profilUtilisateur.user",
        countQuery = "select count(profilUtilisateur) from ProfilUtilisateur profilUtilisateur"
    )
    Page<ProfilUtilisateur> findAllWithToOneRelationships(Pageable pageable);

    @Query("select profilUtilisateur from ProfilUtilisateur profilUtilisateur left join fetch profilUtilisateur.user")
    List<ProfilUtilisateur> findAllWithToOneRelationships();

    @Query(
        "select profilUtilisateur from ProfilUtilisateur profilUtilisateur left join fetch profilUtilisateur.user where profilUtilisateur.id =:id"
    )
    Optional<ProfilUtilisateur> findOneWithToOneRelationships(@Param("id") Long id);
}
