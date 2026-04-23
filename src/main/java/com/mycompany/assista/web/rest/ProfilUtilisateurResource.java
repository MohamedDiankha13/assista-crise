package com.mycompany.assista.web.rest;

import com.mycompany.assista.repository.ProfilUtilisateurRepository;
import com.mycompany.assista.service.ProfilUtilisateurService;
import com.mycompany.assista.service.dto.ProfilUtilisateurDTO;
import com.mycompany.assista.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mycompany.assista.domain.ProfilUtilisateur}.
 */
@RestController
@RequestMapping("/api/profil-utilisateurs")
public class ProfilUtilisateurResource {

    private static final Logger LOG = LoggerFactory.getLogger(ProfilUtilisateurResource.class);

    private static final String ENTITY_NAME = "profilUtilisateur";

    @Value("${jhipster.clientApp.name:assistaCrise}")
    private String applicationName;

    private final ProfilUtilisateurService profilUtilisateurService;

    private final ProfilUtilisateurRepository profilUtilisateurRepository;

    public ProfilUtilisateurResource(
        ProfilUtilisateurService profilUtilisateurService,
        ProfilUtilisateurRepository profilUtilisateurRepository
    ) {
        this.profilUtilisateurService = profilUtilisateurService;
        this.profilUtilisateurRepository = profilUtilisateurRepository;
    }

    /**
     * {@code POST  /profil-utilisateurs} : Create a new profilUtilisateur.
     *
     * @param profilUtilisateurDTO the profilUtilisateurDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new profilUtilisateurDTO, or with status {@code 400 (Bad Request)} if the profilUtilisateur has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ProfilUtilisateurDTO> createProfilUtilisateur(@Valid @RequestBody ProfilUtilisateurDTO profilUtilisateurDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save ProfilUtilisateur : {}", profilUtilisateurDTO);
        if (profilUtilisateurDTO.getId() != null) {
            throw new BadRequestAlertException("A new profilUtilisateur cannot already have an ID", ENTITY_NAME, "idexists");
        }
        profilUtilisateurDTO = profilUtilisateurService.save(profilUtilisateurDTO);
        return ResponseEntity.created(new URI("/api/profil-utilisateurs/" + profilUtilisateurDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, profilUtilisateurDTO.getId().toString()))
            .body(profilUtilisateurDTO);
    }

    /**
     * {@code PUT  /profil-utilisateurs/:id} : Updates an existing profilUtilisateur.
     *
     * @param id the id of the profilUtilisateurDTO to save.
     * @param profilUtilisateurDTO the profilUtilisateurDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated profilUtilisateurDTO,
     * or with status {@code 400 (Bad Request)} if the profilUtilisateurDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the profilUtilisateurDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProfilUtilisateurDTO> updateProfilUtilisateur(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ProfilUtilisateurDTO profilUtilisateurDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ProfilUtilisateur : {}, {}", id, profilUtilisateurDTO);
        if (profilUtilisateurDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, profilUtilisateurDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!profilUtilisateurRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        profilUtilisateurDTO = profilUtilisateurService.update(profilUtilisateurDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, profilUtilisateurDTO.getId().toString()))
            .body(profilUtilisateurDTO);
    }

    /**
     * {@code PATCH  /profil-utilisateurs/:id} : Partial updates given fields of an existing profilUtilisateur, field will ignore if it is null
     *
     * @param id the id of the profilUtilisateurDTO to save.
     * @param profilUtilisateurDTO the profilUtilisateurDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated profilUtilisateurDTO,
     * or with status {@code 400 (Bad Request)} if the profilUtilisateurDTO is not valid,
     * or with status {@code 404 (Not Found)} if the profilUtilisateurDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the profilUtilisateurDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ProfilUtilisateurDTO> partialUpdateProfilUtilisateur(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ProfilUtilisateurDTO profilUtilisateurDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update ProfilUtilisateur partially : {}, {}", id, profilUtilisateurDTO);
        if (profilUtilisateurDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, profilUtilisateurDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!profilUtilisateurRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ProfilUtilisateurDTO> result = profilUtilisateurService.partialUpdate(profilUtilisateurDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, profilUtilisateurDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /profil-utilisateurs} : get all the Profil Utilisateurs.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Profil Utilisateurs in body.
     */
    @GetMapping("")
    public List<ProfilUtilisateurDTO> getAllProfilUtilisateurs(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all ProfilUtilisateurs");
        return profilUtilisateurService.findAll();
    }

    /**
     * {@code GET  /profil-utilisateurs/:id} : get the "id" profilUtilisateur.
     *
     * @param id the id of the profilUtilisateurDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the profilUtilisateurDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProfilUtilisateurDTO> getProfilUtilisateur(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ProfilUtilisateur : {}", id);
        Optional<ProfilUtilisateurDTO> profilUtilisateurDTO = profilUtilisateurService.findOne(id);
        return ResponseUtil.wrapOrNotFound(profilUtilisateurDTO);
    }

    /**
     * {@code DELETE  /profil-utilisateurs/:id} : delete the "id" profilUtilisateur.
     *
     * @param id the id of the profilUtilisateurDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfilUtilisateur(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ProfilUtilisateur : {}", id);
        profilUtilisateurService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
