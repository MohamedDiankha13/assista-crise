package com.mycompany.assista.service;

import com.mycompany.assista.service.dto.ProfilUtilisateurDTO;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.mycompany.assista.domain.ProfilUtilisateur}.
 */
public interface ProfilUtilisateurService {
    /**
     * Save a profilUtilisateur.
     *
     * @param profilUtilisateurDTO the entity to save.
     * @return the persisted entity.
     */
    ProfilUtilisateurDTO save(ProfilUtilisateurDTO profilUtilisateurDTO);

    /**
     * Updates a profilUtilisateur.
     *
     * @param profilUtilisateurDTO the entity to update.
     * @return the persisted entity.
     */
    ProfilUtilisateurDTO update(ProfilUtilisateurDTO profilUtilisateurDTO);

    /**
     * Partially updates a profilUtilisateur.
     *
     * @param profilUtilisateurDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<ProfilUtilisateurDTO> partialUpdate(ProfilUtilisateurDTO profilUtilisateurDTO);

    /**
     * Get all the profilUtilisateurs.
     *
     * @return the list of entities.
     */
    List<ProfilUtilisateurDTO> findAll();

    /**
     * Get all the profilUtilisateurs with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<ProfilUtilisateurDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" profilUtilisateur.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<ProfilUtilisateurDTO> findOne(Long id);

    /**
     * Delete the "id" profilUtilisateur.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
