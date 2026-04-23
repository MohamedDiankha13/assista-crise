package com.mycompany.assista.web.rest;

import static com.mycompany.assista.domain.ProfilUtilisateurAsserts.*;
import static com.mycompany.assista.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.assista.IntegrationTest;
import com.mycompany.assista.domain.ProfilUtilisateur;
import com.mycompany.assista.domain.User;
import com.mycompany.assista.domain.enumeration.RoleUtilisateur;
import com.mycompany.assista.repository.ProfilUtilisateurRepository;
import com.mycompany.assista.repository.UserRepository;
import com.mycompany.assista.service.ProfilUtilisateurService;
import com.mycompany.assista.service.dto.ProfilUtilisateurDTO;
import com.mycompany.assista.service.mapper.ProfilUtilisateurMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link ProfilUtilisateurResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ProfilUtilisateurResourceIT {

    private static final String DEFAULT_TELEPHONE = "AAAAAAAAAA";
    private static final String UPDATED_TELEPHONE = "BBBBBBBBBB";

    private static final RoleUtilisateur DEFAULT_ROLE = RoleUtilisateur.SINISTRE;
    private static final RoleUtilisateur UPDATED_ROLE = RoleUtilisateur.CITOYEN;

    private static final Boolean DEFAULT_BANNI = false;
    private static final Boolean UPDATED_BANNI = true;

    private static final Instant DEFAULT_DATE_INSCRIPTION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_DATE_INSCRIPTION = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Double DEFAULT_LATITUDE = -90D;
    private static final Double UPDATED_LATITUDE = -89D;

    private static final Double DEFAULT_LONGITUDE = -180D;
    private static final Double UPDATED_LONGITUDE = -179D;

    private static final String ENTITY_API_URL = "/api/profil-utilisateurs";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ProfilUtilisateurRepository profilUtilisateurRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private ProfilUtilisateurRepository profilUtilisateurRepositoryMock;

    @Autowired
    private ProfilUtilisateurMapper profilUtilisateurMapper;

    @Mock
    private ProfilUtilisateurService profilUtilisateurServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restProfilUtilisateurMockMvc;

    private ProfilUtilisateur profilUtilisateur;

    private ProfilUtilisateur insertedProfilUtilisateur;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ProfilUtilisateur createEntity(EntityManager em) {
        ProfilUtilisateur profilUtilisateur = new ProfilUtilisateur()
            .telephone(DEFAULT_TELEPHONE)
            .role(DEFAULT_ROLE)
            .banni(DEFAULT_BANNI)
            .dateInscription(DEFAULT_DATE_INSCRIPTION)
            .latitude(DEFAULT_LATITUDE)
            .longitude(DEFAULT_LONGITUDE);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        profilUtilisateur.setUser(user);
        return profilUtilisateur;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ProfilUtilisateur createUpdatedEntity(EntityManager em) {
        ProfilUtilisateur updatedProfilUtilisateur = new ProfilUtilisateur()
            .telephone(UPDATED_TELEPHONE)
            .role(UPDATED_ROLE)
            .banni(UPDATED_BANNI)
            .dateInscription(UPDATED_DATE_INSCRIPTION)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        updatedProfilUtilisateur.setUser(user);
        return updatedProfilUtilisateur;
    }

    @BeforeEach
    void initTest() {
        profilUtilisateur = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedProfilUtilisateur != null) {
            profilUtilisateurRepository.delete(insertedProfilUtilisateur);
            insertedProfilUtilisateur = null;
        }
    }

    @Test
    @Transactional
    void createProfilUtilisateur() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ProfilUtilisateur
        ProfilUtilisateurDTO profilUtilisateurDTO = profilUtilisateurMapper.toDto(profilUtilisateur);
        var returnedProfilUtilisateurDTO = om.readValue(
            restProfilUtilisateurMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(profilUtilisateurDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ProfilUtilisateurDTO.class
        );

        // Validate the ProfilUtilisateur in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedProfilUtilisateur = profilUtilisateurMapper.toEntity(returnedProfilUtilisateurDTO);
        assertProfilUtilisateurUpdatableFieldsEquals(returnedProfilUtilisateur, getPersistedProfilUtilisateur(returnedProfilUtilisateur));

        insertedProfilUtilisateur = returnedProfilUtilisateur;
    }

    @Test
    @Transactional
    void createProfilUtilisateurWithExistingId() throws Exception {
        // Create the ProfilUtilisateur with an existing ID
        profilUtilisateur.setId(1L);
        ProfilUtilisateurDTO profilUtilisateurDTO = profilUtilisateurMapper.toDto(profilUtilisateur);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restProfilUtilisateurMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(profilUtilisateurDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ProfilUtilisateur in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkRoleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        profilUtilisateur.setRole(null);

        // Create the ProfilUtilisateur, which fails.
        ProfilUtilisateurDTO profilUtilisateurDTO = profilUtilisateurMapper.toDto(profilUtilisateur);

        restProfilUtilisateurMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(profilUtilisateurDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkBanniIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        profilUtilisateur.setBanni(null);

        // Create the ProfilUtilisateur, which fails.
        ProfilUtilisateurDTO profilUtilisateurDTO = profilUtilisateurMapper.toDto(profilUtilisateur);

        restProfilUtilisateurMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(profilUtilisateurDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDateInscriptionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        profilUtilisateur.setDateInscription(null);

        // Create the ProfilUtilisateur, which fails.
        ProfilUtilisateurDTO profilUtilisateurDTO = profilUtilisateurMapper.toDto(profilUtilisateur);

        restProfilUtilisateurMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(profilUtilisateurDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllProfilUtilisateurs() throws Exception {
        // Initialize the database
        insertedProfilUtilisateur = profilUtilisateurRepository.saveAndFlush(profilUtilisateur);

        // Get all the profilUtilisateurList
        restProfilUtilisateurMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(profilUtilisateur.getId().intValue())))
            .andExpect(jsonPath("$.[*].telephone").value(hasItem(DEFAULT_TELEPHONE)))
            .andExpect(jsonPath("$.[*].role").value(hasItem(DEFAULT_ROLE.toString())))
            .andExpect(jsonPath("$.[*].banni").value(hasItem(DEFAULT_BANNI)))
            .andExpect(jsonPath("$.[*].dateInscription").value(hasItem(DEFAULT_DATE_INSCRIPTION.toString())))
            .andExpect(jsonPath("$.[*].latitude").value(hasItem(DEFAULT_LATITUDE)))
            .andExpect(jsonPath("$.[*].longitude").value(hasItem(DEFAULT_LONGITUDE)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllProfilUtilisateursWithEagerRelationshipsIsEnabled() throws Exception {
        when(profilUtilisateurServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restProfilUtilisateurMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(profilUtilisateurServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllProfilUtilisateursWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(profilUtilisateurServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restProfilUtilisateurMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(profilUtilisateurRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getProfilUtilisateur() throws Exception {
        // Initialize the database
        insertedProfilUtilisateur = profilUtilisateurRepository.saveAndFlush(profilUtilisateur);

        // Get the profilUtilisateur
        restProfilUtilisateurMockMvc
            .perform(get(ENTITY_API_URL_ID, profilUtilisateur.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(profilUtilisateur.getId().intValue()))
            .andExpect(jsonPath("$.telephone").value(DEFAULT_TELEPHONE))
            .andExpect(jsonPath("$.role").value(DEFAULT_ROLE.toString()))
            .andExpect(jsonPath("$.banni").value(DEFAULT_BANNI))
            .andExpect(jsonPath("$.dateInscription").value(DEFAULT_DATE_INSCRIPTION.toString()))
            .andExpect(jsonPath("$.latitude").value(DEFAULT_LATITUDE))
            .andExpect(jsonPath("$.longitude").value(DEFAULT_LONGITUDE));
    }

    @Test
    @Transactional
    void getNonExistingProfilUtilisateur() throws Exception {
        // Get the profilUtilisateur
        restProfilUtilisateurMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingProfilUtilisateur() throws Exception {
        // Initialize the database
        insertedProfilUtilisateur = profilUtilisateurRepository.saveAndFlush(profilUtilisateur);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the profilUtilisateur
        ProfilUtilisateur updatedProfilUtilisateur = profilUtilisateurRepository.findById(profilUtilisateur.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedProfilUtilisateur are not directly saved in db
        em.detach(updatedProfilUtilisateur);
        updatedProfilUtilisateur
            .telephone(UPDATED_TELEPHONE)
            .role(UPDATED_ROLE)
            .banni(UPDATED_BANNI)
            .dateInscription(UPDATED_DATE_INSCRIPTION)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE);
        ProfilUtilisateurDTO profilUtilisateurDTO = profilUtilisateurMapper.toDto(updatedProfilUtilisateur);

        restProfilUtilisateurMockMvc
            .perform(
                put(ENTITY_API_URL_ID, profilUtilisateurDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(profilUtilisateurDTO))
            )
            .andExpect(status().isOk());

        // Validate the ProfilUtilisateur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedProfilUtilisateurToMatchAllProperties(updatedProfilUtilisateur);
    }

    @Test
    @Transactional
    void putNonExistingProfilUtilisateur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        profilUtilisateur.setId(longCount.incrementAndGet());

        // Create the ProfilUtilisateur
        ProfilUtilisateurDTO profilUtilisateurDTO = profilUtilisateurMapper.toDto(profilUtilisateur);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProfilUtilisateurMockMvc
            .perform(
                put(ENTITY_API_URL_ID, profilUtilisateurDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(profilUtilisateurDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProfilUtilisateur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchProfilUtilisateur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        profilUtilisateur.setId(longCount.incrementAndGet());

        // Create the ProfilUtilisateur
        ProfilUtilisateurDTO profilUtilisateurDTO = profilUtilisateurMapper.toDto(profilUtilisateur);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProfilUtilisateurMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(profilUtilisateurDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProfilUtilisateur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamProfilUtilisateur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        profilUtilisateur.setId(longCount.incrementAndGet());

        // Create the ProfilUtilisateur
        ProfilUtilisateurDTO profilUtilisateurDTO = profilUtilisateurMapper.toDto(profilUtilisateur);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProfilUtilisateurMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(profilUtilisateurDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ProfilUtilisateur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateProfilUtilisateurWithPatch() throws Exception {
        // Initialize the database
        insertedProfilUtilisateur = profilUtilisateurRepository.saveAndFlush(profilUtilisateur);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the profilUtilisateur using partial update
        ProfilUtilisateur partialUpdatedProfilUtilisateur = new ProfilUtilisateur();
        partialUpdatedProfilUtilisateur.setId(profilUtilisateur.getId());

        partialUpdatedProfilUtilisateur
            .telephone(UPDATED_TELEPHONE)
            .role(UPDATED_ROLE)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE);

        restProfilUtilisateurMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProfilUtilisateur.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedProfilUtilisateur))
            )
            .andExpect(status().isOk());

        // Validate the ProfilUtilisateur in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertProfilUtilisateurUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedProfilUtilisateur, profilUtilisateur),
            getPersistedProfilUtilisateur(profilUtilisateur)
        );
    }

    @Test
    @Transactional
    void fullUpdateProfilUtilisateurWithPatch() throws Exception {
        // Initialize the database
        insertedProfilUtilisateur = profilUtilisateurRepository.saveAndFlush(profilUtilisateur);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the profilUtilisateur using partial update
        ProfilUtilisateur partialUpdatedProfilUtilisateur = new ProfilUtilisateur();
        partialUpdatedProfilUtilisateur.setId(profilUtilisateur.getId());

        partialUpdatedProfilUtilisateur
            .telephone(UPDATED_TELEPHONE)
            .role(UPDATED_ROLE)
            .banni(UPDATED_BANNI)
            .dateInscription(UPDATED_DATE_INSCRIPTION)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE);

        restProfilUtilisateurMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProfilUtilisateur.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedProfilUtilisateur))
            )
            .andExpect(status().isOk());

        // Validate the ProfilUtilisateur in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertProfilUtilisateurUpdatableFieldsEquals(
            partialUpdatedProfilUtilisateur,
            getPersistedProfilUtilisateur(partialUpdatedProfilUtilisateur)
        );
    }

    @Test
    @Transactional
    void patchNonExistingProfilUtilisateur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        profilUtilisateur.setId(longCount.incrementAndGet());

        // Create the ProfilUtilisateur
        ProfilUtilisateurDTO profilUtilisateurDTO = profilUtilisateurMapper.toDto(profilUtilisateur);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProfilUtilisateurMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, profilUtilisateurDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(profilUtilisateurDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProfilUtilisateur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchProfilUtilisateur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        profilUtilisateur.setId(longCount.incrementAndGet());

        // Create the ProfilUtilisateur
        ProfilUtilisateurDTO profilUtilisateurDTO = profilUtilisateurMapper.toDto(profilUtilisateur);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProfilUtilisateurMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(profilUtilisateurDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProfilUtilisateur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamProfilUtilisateur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        profilUtilisateur.setId(longCount.incrementAndGet());

        // Create the ProfilUtilisateur
        ProfilUtilisateurDTO profilUtilisateurDTO = profilUtilisateurMapper.toDto(profilUtilisateur);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProfilUtilisateurMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(profilUtilisateurDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ProfilUtilisateur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteProfilUtilisateur() throws Exception {
        // Initialize the database
        insertedProfilUtilisateur = profilUtilisateurRepository.saveAndFlush(profilUtilisateur);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the profilUtilisateur
        restProfilUtilisateurMockMvc
            .perform(delete(ENTITY_API_URL_ID, profilUtilisateur.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return profilUtilisateurRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected ProfilUtilisateur getPersistedProfilUtilisateur(ProfilUtilisateur profilUtilisateur) {
        return profilUtilisateurRepository.findById(profilUtilisateur.getId()).orElseThrow();
    }

    protected void assertPersistedProfilUtilisateurToMatchAllProperties(ProfilUtilisateur expectedProfilUtilisateur) {
        assertProfilUtilisateurAllPropertiesEquals(expectedProfilUtilisateur, getPersistedProfilUtilisateur(expectedProfilUtilisateur));
    }

    protected void assertPersistedProfilUtilisateurToMatchUpdatableProperties(ProfilUtilisateur expectedProfilUtilisateur) {
        assertProfilUtilisateurAllUpdatablePropertiesEquals(
            expectedProfilUtilisateur,
            getPersistedProfilUtilisateur(expectedProfilUtilisateur)
        );
    }
}
