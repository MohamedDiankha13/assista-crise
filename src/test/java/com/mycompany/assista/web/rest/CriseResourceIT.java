package com.mycompany.assista.web.rest;

import static com.mycompany.assista.domain.CriseAsserts.*;
import static com.mycompany.assista.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.assista.IntegrationTest;
import com.mycompany.assista.domain.Crise;
import com.mycompany.assista.domain.User;
import com.mycompany.assista.domain.enumeration.StatutCrise;
import com.mycompany.assista.domain.enumeration.TypeCrise;
import com.mycompany.assista.repository.CriseRepository;
import com.mycompany.assista.repository.UserRepository;
import com.mycompany.assista.repository.search.CriseSearchRepository;
import com.mycompany.assista.service.CriseService;
import com.mycompany.assista.service.dto.CriseDTO;
import com.mycompany.assista.service.mapper.CriseMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.assertj.core.util.IterableUtil;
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
import org.springframework.data.util.Streamable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link CriseResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class CriseResourceIT {

    private static final String DEFAULT_TITRE = "AAAAAAAAAA";
    private static final String UPDATED_TITRE = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final TypeCrise DEFAULT_TYPE_CRISE = TypeCrise.FEU_FORET;
    private static final TypeCrise UPDATED_TYPE_CRISE = TypeCrise.INONDATION;

    private static final StatutCrise DEFAULT_STATUT = StatutCrise.ACTIVE;
    private static final StatutCrise UPDATED_STATUT = StatutCrise.FERMEE;

    private static final Instant DEFAULT_DATE_DEBUT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_DATE_DEBUT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_DATE_FERMETURE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_DATE_FERMETURE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Double DEFAULT_LATITUDE = -90D;
    private static final Double UPDATED_LATITUDE = -89D;
    private static final Double SMALLER_LATITUDE = -90D - 1D;

    private static final Double DEFAULT_LONGITUDE = -180D;
    private static final Double UPDATED_LONGITUDE = -179D;
    private static final Double SMALLER_LONGITUDE = -180D - 1D;

    private static final String DEFAULT_COMMUNE = "AAAAAAAAAA";
    private static final String UPDATED_COMMUNE = "BBBBBBBBBB";

    private static final String DEFAULT_DEPARTEMENT = "AAAAAAAAAA";
    private static final String UPDATED_DEPARTEMENT = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/crises";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/crises/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private CriseRepository criseRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private CriseRepository criseRepositoryMock;

    @Autowired
    private CriseMapper criseMapper;

    @Mock
    private CriseService criseServiceMock;

    @Autowired
    private CriseSearchRepository criseSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCriseMockMvc;

    private Crise crise;

    private Crise insertedCrise;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Crise createEntity(EntityManager em) {
        Crise crise = new Crise()
            .titre(DEFAULT_TITRE)
            .description(DEFAULT_DESCRIPTION)
            .typeCrise(DEFAULT_TYPE_CRISE)
            .statut(DEFAULT_STATUT)
            .dateDebut(DEFAULT_DATE_DEBUT)
            .dateFermeture(DEFAULT_DATE_FERMETURE)
            .latitude(DEFAULT_LATITUDE)
            .longitude(DEFAULT_LONGITUDE)
            .commune(DEFAULT_COMMUNE)
            .departement(DEFAULT_DEPARTEMENT);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        crise.setDeclarant(user);
        return crise;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Crise createUpdatedEntity(EntityManager em) {
        Crise updatedCrise = new Crise()
            .titre(UPDATED_TITRE)
            .description(UPDATED_DESCRIPTION)
            .typeCrise(UPDATED_TYPE_CRISE)
            .statut(UPDATED_STATUT)
            .dateDebut(UPDATED_DATE_DEBUT)
            .dateFermeture(UPDATED_DATE_FERMETURE)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE)
            .commune(UPDATED_COMMUNE)
            .departement(UPDATED_DEPARTEMENT);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        updatedCrise.setDeclarant(user);
        return updatedCrise;
    }

    @BeforeEach
    void initTest() {
        crise = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedCrise != null) {
            criseRepository.delete(insertedCrise);
            criseSearchRepository.delete(insertedCrise);
            insertedCrise = null;
        }
    }

    @Test
    @Transactional
    void createCrise() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());
        // Create the Crise
        CriseDTO criseDTO = criseMapper.toDto(crise);
        var returnedCriseDTO = om.readValue(
            restCriseMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(criseDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            CriseDTO.class
        );

        // Validate the Crise in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedCrise = criseMapper.toEntity(returnedCriseDTO);
        assertCriseUpdatableFieldsEquals(returnedCrise, getPersistedCrise(returnedCrise));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedCrise = returnedCrise;
    }

    @Test
    @Transactional
    void createCriseWithExistingId() throws Exception {
        // Create the Crise with an existing ID
        crise.setId(1L);
        CriseDTO criseDTO = criseMapper.toDto(crise);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restCriseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(criseDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Crise in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTitreIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());
        // set the field null
        crise.setTitre(null);

        // Create the Crise, which fails.
        CriseDTO criseDTO = criseMapper.toDto(crise);

        restCriseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(criseDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTypeCriseIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());
        // set the field null
        crise.setTypeCrise(null);

        // Create the Crise, which fails.
        CriseDTO criseDTO = criseMapper.toDto(crise);

        restCriseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(criseDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatutIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());
        // set the field null
        crise.setStatut(null);

        // Create the Crise, which fails.
        CriseDTO criseDTO = criseMapper.toDto(crise);

        restCriseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(criseDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDateDebutIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());
        // set the field null
        crise.setDateDebut(null);

        // Create the Crise, which fails.
        CriseDTO criseDTO = criseMapper.toDto(crise);

        restCriseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(criseDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkLatitudeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());
        // set the field null
        crise.setLatitude(null);

        // Create the Crise, which fails.
        CriseDTO criseDTO = criseMapper.toDto(crise);

        restCriseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(criseDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkLongitudeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());
        // set the field null
        crise.setLongitude(null);

        // Create the Crise, which fails.
        CriseDTO criseDTO = criseMapper.toDto(crise);

        restCriseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(criseDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCommuneIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());
        // set the field null
        crise.setCommune(null);

        // Create the Crise, which fails.
        CriseDTO criseDTO = criseMapper.toDto(crise);

        restCriseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(criseDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDepartementIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());
        // set the field null
        crise.setDepartement(null);

        // Create the Crise, which fails.
        CriseDTO criseDTO = criseMapper.toDto(crise);

        restCriseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(criseDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllCrises() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList
        restCriseMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(crise.getId().intValue())))
            .andExpect(jsonPath("$.[*].titre").value(hasItem(DEFAULT_TITRE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].typeCrise").value(hasItem(DEFAULT_TYPE_CRISE.toString())))
            .andExpect(jsonPath("$.[*].statut").value(hasItem(DEFAULT_STATUT.toString())))
            .andExpect(jsonPath("$.[*].dateDebut").value(hasItem(DEFAULT_DATE_DEBUT.toString())))
            .andExpect(jsonPath("$.[*].dateFermeture").value(hasItem(DEFAULT_DATE_FERMETURE.toString())))
            .andExpect(jsonPath("$.[*].latitude").value(hasItem(DEFAULT_LATITUDE)))
            .andExpect(jsonPath("$.[*].longitude").value(hasItem(DEFAULT_LONGITUDE)))
            .andExpect(jsonPath("$.[*].commune").value(hasItem(DEFAULT_COMMUNE)))
            .andExpect(jsonPath("$.[*].departement").value(hasItem(DEFAULT_DEPARTEMENT)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCrisesWithEagerRelationshipsIsEnabled() throws Exception {
        when(criseServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCriseMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(criseServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCrisesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(criseServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCriseMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(criseRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getCrise() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get the crise
        restCriseMockMvc
            .perform(get(ENTITY_API_URL_ID, crise.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(crise.getId().intValue()))
            .andExpect(jsonPath("$.titre").value(DEFAULT_TITRE))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.typeCrise").value(DEFAULT_TYPE_CRISE.toString()))
            .andExpect(jsonPath("$.statut").value(DEFAULT_STATUT.toString()))
            .andExpect(jsonPath("$.dateDebut").value(DEFAULT_DATE_DEBUT.toString()))
            .andExpect(jsonPath("$.dateFermeture").value(DEFAULT_DATE_FERMETURE.toString()))
            .andExpect(jsonPath("$.latitude").value(DEFAULT_LATITUDE))
            .andExpect(jsonPath("$.longitude").value(DEFAULT_LONGITUDE))
            .andExpect(jsonPath("$.commune").value(DEFAULT_COMMUNE))
            .andExpect(jsonPath("$.departement").value(DEFAULT_DEPARTEMENT));
    }

    @Test
    @Transactional
    void getCrisesByIdFiltering() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        Long id = crise.getId();

        defaultCriseFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultCriseFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultCriseFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllCrisesByTitreIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where titre equals to
        defaultCriseFiltering("titre.equals=" + DEFAULT_TITRE, "titre.equals=" + UPDATED_TITRE);
    }

    @Test
    @Transactional
    void getAllCrisesByTitreIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where titre in
        defaultCriseFiltering("titre.in=" + DEFAULT_TITRE + "," + UPDATED_TITRE, "titre.in=" + UPDATED_TITRE);
    }

    @Test
    @Transactional
    void getAllCrisesByTitreIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where titre is not null
        defaultCriseFiltering("titre.specified=true", "titre.specified=false");
    }

    @Test
    @Transactional
    void getAllCrisesByTitreContainsSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where titre contains
        defaultCriseFiltering("titre.contains=" + DEFAULT_TITRE, "titre.contains=" + UPDATED_TITRE);
    }

    @Test
    @Transactional
    void getAllCrisesByTitreNotContainsSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where titre does not contain
        defaultCriseFiltering("titre.doesNotContain=" + UPDATED_TITRE, "titre.doesNotContain=" + DEFAULT_TITRE);
    }

    @Test
    @Transactional
    void getAllCrisesByTypeCriseIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where typeCrise equals to
        defaultCriseFiltering("typeCrise.equals=" + DEFAULT_TYPE_CRISE, "typeCrise.equals=" + UPDATED_TYPE_CRISE);
    }

    @Test
    @Transactional
    void getAllCrisesByTypeCriseIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where typeCrise in
        defaultCriseFiltering("typeCrise.in=" + DEFAULT_TYPE_CRISE + "," + UPDATED_TYPE_CRISE, "typeCrise.in=" + UPDATED_TYPE_CRISE);
    }

    @Test
    @Transactional
    void getAllCrisesByTypeCriseIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where typeCrise is not null
        defaultCriseFiltering("typeCrise.specified=true", "typeCrise.specified=false");
    }

    @Test
    @Transactional
    void getAllCrisesByStatutIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where statut equals to
        defaultCriseFiltering("statut.equals=" + DEFAULT_STATUT, "statut.equals=" + UPDATED_STATUT);
    }

    @Test
    @Transactional
    void getAllCrisesByStatutIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where statut in
        defaultCriseFiltering("statut.in=" + DEFAULT_STATUT + "," + UPDATED_STATUT, "statut.in=" + UPDATED_STATUT);
    }

    @Test
    @Transactional
    void getAllCrisesByStatutIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where statut is not null
        defaultCriseFiltering("statut.specified=true", "statut.specified=false");
    }

    @Test
    @Transactional
    void getAllCrisesByDateDebutIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where dateDebut equals to
        defaultCriseFiltering("dateDebut.equals=" + DEFAULT_DATE_DEBUT, "dateDebut.equals=" + UPDATED_DATE_DEBUT);
    }

    @Test
    @Transactional
    void getAllCrisesByDateDebutIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where dateDebut in
        defaultCriseFiltering("dateDebut.in=" + DEFAULT_DATE_DEBUT + "," + UPDATED_DATE_DEBUT, "dateDebut.in=" + UPDATED_DATE_DEBUT);
    }

    @Test
    @Transactional
    void getAllCrisesByDateDebutIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where dateDebut is not null
        defaultCriseFiltering("dateDebut.specified=true", "dateDebut.specified=false");
    }

    @Test
    @Transactional
    void getAllCrisesByDateFermetureIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where dateFermeture equals to
        defaultCriseFiltering("dateFermeture.equals=" + DEFAULT_DATE_FERMETURE, "dateFermeture.equals=" + UPDATED_DATE_FERMETURE);
    }

    @Test
    @Transactional
    void getAllCrisesByDateFermetureIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where dateFermeture in
        defaultCriseFiltering(
            "dateFermeture.in=" + DEFAULT_DATE_FERMETURE + "," + UPDATED_DATE_FERMETURE,
            "dateFermeture.in=" + UPDATED_DATE_FERMETURE
        );
    }

    @Test
    @Transactional
    void getAllCrisesByDateFermetureIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where dateFermeture is not null
        defaultCriseFiltering("dateFermeture.specified=true", "dateFermeture.specified=false");
    }

    @Test
    @Transactional
    void getAllCrisesByLatitudeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where latitude equals to
        defaultCriseFiltering("latitude.equals=" + DEFAULT_LATITUDE, "latitude.equals=" + UPDATED_LATITUDE);
    }

    @Test
    @Transactional
    void getAllCrisesByLatitudeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where latitude in
        defaultCriseFiltering("latitude.in=" + DEFAULT_LATITUDE + "," + UPDATED_LATITUDE, "latitude.in=" + UPDATED_LATITUDE);
    }

    @Test
    @Transactional
    void getAllCrisesByLatitudeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where latitude is not null
        defaultCriseFiltering("latitude.specified=true", "latitude.specified=false");
    }

    @Test
    @Transactional
    void getAllCrisesByLatitudeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where latitude is greater than or equal to
        defaultCriseFiltering("latitude.greaterThanOrEqual=" + DEFAULT_LATITUDE, "latitude.greaterThanOrEqual=" + (DEFAULT_LATITUDE + 1));
    }

    @Test
    @Transactional
    void getAllCrisesByLatitudeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where latitude is less than or equal to
        defaultCriseFiltering("latitude.lessThanOrEqual=" + DEFAULT_LATITUDE, "latitude.lessThanOrEqual=" + SMALLER_LATITUDE);
    }

    @Test
    @Transactional
    void getAllCrisesByLatitudeIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where latitude is less than
        defaultCriseFiltering("latitude.lessThan=" + (DEFAULT_LATITUDE + 1), "latitude.lessThan=" + DEFAULT_LATITUDE);
    }

    @Test
    @Transactional
    void getAllCrisesByLatitudeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where latitude is greater than
        defaultCriseFiltering("latitude.greaterThan=" + SMALLER_LATITUDE, "latitude.greaterThan=" + DEFAULT_LATITUDE);
    }

    @Test
    @Transactional
    void getAllCrisesByLongitudeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where longitude equals to
        defaultCriseFiltering("longitude.equals=" + DEFAULT_LONGITUDE, "longitude.equals=" + UPDATED_LONGITUDE);
    }

    @Test
    @Transactional
    void getAllCrisesByLongitudeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where longitude in
        defaultCriseFiltering("longitude.in=" + DEFAULT_LONGITUDE + "," + UPDATED_LONGITUDE, "longitude.in=" + UPDATED_LONGITUDE);
    }

    @Test
    @Transactional
    void getAllCrisesByLongitudeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where longitude is not null
        defaultCriseFiltering("longitude.specified=true", "longitude.specified=false");
    }

    @Test
    @Transactional
    void getAllCrisesByLongitudeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where longitude is greater than or equal to
        defaultCriseFiltering(
            "longitude.greaterThanOrEqual=" + DEFAULT_LONGITUDE,
            "longitude.greaterThanOrEqual=" + (DEFAULT_LONGITUDE + 1)
        );
    }

    @Test
    @Transactional
    void getAllCrisesByLongitudeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where longitude is less than or equal to
        defaultCriseFiltering("longitude.lessThanOrEqual=" + DEFAULT_LONGITUDE, "longitude.lessThanOrEqual=" + SMALLER_LONGITUDE);
    }

    @Test
    @Transactional
    void getAllCrisesByLongitudeIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where longitude is less than
        defaultCriseFiltering("longitude.lessThan=" + (DEFAULT_LONGITUDE + 1), "longitude.lessThan=" + DEFAULT_LONGITUDE);
    }

    @Test
    @Transactional
    void getAllCrisesByLongitudeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where longitude is greater than
        defaultCriseFiltering("longitude.greaterThan=" + SMALLER_LONGITUDE, "longitude.greaterThan=" + DEFAULT_LONGITUDE);
    }

    @Test
    @Transactional
    void getAllCrisesByCommuneIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where commune equals to
        defaultCriseFiltering("commune.equals=" + DEFAULT_COMMUNE, "commune.equals=" + UPDATED_COMMUNE);
    }

    @Test
    @Transactional
    void getAllCrisesByCommuneIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where commune in
        defaultCriseFiltering("commune.in=" + DEFAULT_COMMUNE + "," + UPDATED_COMMUNE, "commune.in=" + UPDATED_COMMUNE);
    }

    @Test
    @Transactional
    void getAllCrisesByCommuneIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where commune is not null
        defaultCriseFiltering("commune.specified=true", "commune.specified=false");
    }

    @Test
    @Transactional
    void getAllCrisesByCommuneContainsSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where commune contains
        defaultCriseFiltering("commune.contains=" + DEFAULT_COMMUNE, "commune.contains=" + UPDATED_COMMUNE);
    }

    @Test
    @Transactional
    void getAllCrisesByCommuneNotContainsSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where commune does not contain
        defaultCriseFiltering("commune.doesNotContain=" + UPDATED_COMMUNE, "commune.doesNotContain=" + DEFAULT_COMMUNE);
    }

    @Test
    @Transactional
    void getAllCrisesByDepartementIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where departement equals to
        defaultCriseFiltering("departement.equals=" + DEFAULT_DEPARTEMENT, "departement.equals=" + UPDATED_DEPARTEMENT);
    }

    @Test
    @Transactional
    void getAllCrisesByDepartementIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where departement in
        defaultCriseFiltering("departement.in=" + DEFAULT_DEPARTEMENT + "," + UPDATED_DEPARTEMENT, "departement.in=" + UPDATED_DEPARTEMENT);
    }

    @Test
    @Transactional
    void getAllCrisesByDepartementIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where departement is not null
        defaultCriseFiltering("departement.specified=true", "departement.specified=false");
    }

    @Test
    @Transactional
    void getAllCrisesByDepartementContainsSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where departement contains
        defaultCriseFiltering("departement.contains=" + DEFAULT_DEPARTEMENT, "departement.contains=" + UPDATED_DEPARTEMENT);
    }

    @Test
    @Transactional
    void getAllCrisesByDepartementNotContainsSomething() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        // Get all the criseList where departement does not contain
        defaultCriseFiltering("departement.doesNotContain=" + UPDATED_DEPARTEMENT, "departement.doesNotContain=" + DEFAULT_DEPARTEMENT);
    }

    @Test
    @Transactional
    void getAllCrisesByDeclarantIsEqualToSomething() throws Exception {
        User declarant;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            criseRepository.saveAndFlush(crise);
            declarant = UserResourceIT.createEntity();
        } else {
            declarant = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(declarant);
        em.flush();
        crise.setDeclarant(declarant);
        criseRepository.saveAndFlush(crise);
        Long declarantId = declarant.getId();
        // Get all the criseList where declarant equals to declarantId
        defaultCriseShouldBeFound("declarantId.equals=" + declarantId);

        // Get all the criseList where declarant equals to (declarantId + 1)
        defaultCriseShouldNotBeFound("declarantId.equals=" + (declarantId + 1));
    }

    @Test
    @Transactional
    void getAllCrisesBySinistresIsEqualToSomething() throws Exception {
        User sinistres;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            criseRepository.saveAndFlush(crise);
            sinistres = UserResourceIT.createEntity();
        } else {
            sinistres = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(sinistres);
        em.flush();
        crise.addSinistres(sinistres);
        criseRepository.saveAndFlush(crise);
        Long sinistresId = sinistres.getId();
        // Get all the criseList where sinistres equals to sinistresId
        defaultCriseShouldBeFound("sinistresId.equals=" + sinistresId);

        // Get all the criseList where sinistres equals to (sinistresId + 1)
        defaultCriseShouldNotBeFound("sinistresId.equals=" + (sinistresId + 1));
    }

    private void defaultCriseFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultCriseShouldBeFound(shouldBeFound);
        defaultCriseShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultCriseShouldBeFound(String filter) throws Exception {
        restCriseMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(crise.getId().intValue())))
            .andExpect(jsonPath("$.[*].titre").value(hasItem(DEFAULT_TITRE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].typeCrise").value(hasItem(DEFAULT_TYPE_CRISE.toString())))
            .andExpect(jsonPath("$.[*].statut").value(hasItem(DEFAULT_STATUT.toString())))
            .andExpect(jsonPath("$.[*].dateDebut").value(hasItem(DEFAULT_DATE_DEBUT.toString())))
            .andExpect(jsonPath("$.[*].dateFermeture").value(hasItem(DEFAULT_DATE_FERMETURE.toString())))
            .andExpect(jsonPath("$.[*].latitude").value(hasItem(DEFAULT_LATITUDE)))
            .andExpect(jsonPath("$.[*].longitude").value(hasItem(DEFAULT_LONGITUDE)))
            .andExpect(jsonPath("$.[*].commune").value(hasItem(DEFAULT_COMMUNE)))
            .andExpect(jsonPath("$.[*].departement").value(hasItem(DEFAULT_DEPARTEMENT)));

        // Check, that the count call also returns 1
        restCriseMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultCriseShouldNotBeFound(String filter) throws Exception {
        restCriseMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restCriseMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingCrise() throws Exception {
        // Get the crise
        restCriseMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCrise() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        criseSearchRepository.save(crise);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());

        // Update the crise
        Crise updatedCrise = criseRepository.findById(crise.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedCrise are not directly saved in db
        em.detach(updatedCrise);
        updatedCrise
            .titre(UPDATED_TITRE)
            .description(UPDATED_DESCRIPTION)
            .typeCrise(UPDATED_TYPE_CRISE)
            .statut(UPDATED_STATUT)
            .dateDebut(UPDATED_DATE_DEBUT)
            .dateFermeture(UPDATED_DATE_FERMETURE)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE)
            .commune(UPDATED_COMMUNE)
            .departement(UPDATED_DEPARTEMENT);
        CriseDTO criseDTO = criseMapper.toDto(updatedCrise);

        restCriseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, criseDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(criseDTO))
            )
            .andExpect(status().isOk());

        // Validate the Crise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedCriseToMatchAllProperties(updatedCrise);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Crise> criseSearchList = Streamable.of(criseSearchRepository.findAll()).toList();
                Crise testCriseSearch = criseSearchList.get(searchDatabaseSizeAfter - 1);

                assertCriseAllPropertiesEquals(testCriseSearch, updatedCrise);
            });
    }

    @Test
    @Transactional
    void putNonExistingCrise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());
        crise.setId(longCount.incrementAndGet());

        // Create the Crise
        CriseDTO criseDTO = criseMapper.toDto(crise);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCriseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, criseDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(criseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Crise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchCrise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());
        crise.setId(longCount.incrementAndGet());

        // Create the Crise
        CriseDTO criseDTO = criseMapper.toDto(crise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCriseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(criseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Crise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCrise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());
        crise.setId(longCount.incrementAndGet());

        // Create the Crise
        CriseDTO criseDTO = criseMapper.toDto(crise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCriseMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(criseDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Crise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateCriseWithPatch() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the crise using partial update
        Crise partialUpdatedCrise = new Crise();
        partialUpdatedCrise.setId(crise.getId());

        partialUpdatedCrise
            .titre(UPDATED_TITRE)
            .description(UPDATED_DESCRIPTION)
            .typeCrise(UPDATED_TYPE_CRISE)
            .statut(UPDATED_STATUT)
            .dateDebut(UPDATED_DATE_DEBUT)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE)
            .commune(UPDATED_COMMUNE)
            .departement(UPDATED_DEPARTEMENT);

        restCriseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCrise.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCrise))
            )
            .andExpect(status().isOk());

        // Validate the Crise in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCriseUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedCrise, crise), getPersistedCrise(crise));
    }

    @Test
    @Transactional
    void fullUpdateCriseWithPatch() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the crise using partial update
        Crise partialUpdatedCrise = new Crise();
        partialUpdatedCrise.setId(crise.getId());

        partialUpdatedCrise
            .titre(UPDATED_TITRE)
            .description(UPDATED_DESCRIPTION)
            .typeCrise(UPDATED_TYPE_CRISE)
            .statut(UPDATED_STATUT)
            .dateDebut(UPDATED_DATE_DEBUT)
            .dateFermeture(UPDATED_DATE_FERMETURE)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE)
            .commune(UPDATED_COMMUNE)
            .departement(UPDATED_DEPARTEMENT);

        restCriseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCrise.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCrise))
            )
            .andExpect(status().isOk());

        // Validate the Crise in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCriseUpdatableFieldsEquals(partialUpdatedCrise, getPersistedCrise(partialUpdatedCrise));
    }

    @Test
    @Transactional
    void patchNonExistingCrise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());
        crise.setId(longCount.incrementAndGet());

        // Create the Crise
        CriseDTO criseDTO = criseMapper.toDto(crise);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCriseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, criseDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(criseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Crise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCrise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());
        crise.setId(longCount.incrementAndGet());

        // Create the Crise
        CriseDTO criseDTO = criseMapper.toDto(crise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCriseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(criseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Crise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCrise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());
        crise.setId(longCount.incrementAndGet());

        // Create the Crise
        CriseDTO criseDTO = criseMapper.toDto(crise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCriseMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(criseDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Crise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteCrise() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);
        criseRepository.save(crise);
        criseSearchRepository.save(crise);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the crise
        restCriseMockMvc
            .perform(delete(ENTITY_API_URL_ID, crise.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(criseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchCrise() throws Exception {
        // Initialize the database
        insertedCrise = criseRepository.saveAndFlush(crise);
        criseSearchRepository.save(crise);

        // Search the crise
        restCriseMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + crise.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(crise.getId().intValue())))
            .andExpect(jsonPath("$.[*].titre").value(hasItem(DEFAULT_TITRE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION.toString())))
            .andExpect(jsonPath("$.[*].typeCrise").value(hasItem(DEFAULT_TYPE_CRISE.toString())))
            .andExpect(jsonPath("$.[*].statut").value(hasItem(DEFAULT_STATUT.toString())))
            .andExpect(jsonPath("$.[*].dateDebut").value(hasItem(DEFAULT_DATE_DEBUT.toString())))
            .andExpect(jsonPath("$.[*].dateFermeture").value(hasItem(DEFAULT_DATE_FERMETURE.toString())))
            .andExpect(jsonPath("$.[*].latitude").value(hasItem(DEFAULT_LATITUDE)))
            .andExpect(jsonPath("$.[*].longitude").value(hasItem(DEFAULT_LONGITUDE)))
            .andExpect(jsonPath("$.[*].commune").value(hasItem(DEFAULT_COMMUNE)))
            .andExpect(jsonPath("$.[*].departement").value(hasItem(DEFAULT_DEPARTEMENT)));
    }

    protected long getRepositoryCount() {
        return criseRepository.count();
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

    protected Crise getPersistedCrise(Crise crise) {
        return criseRepository.findById(crise.getId()).orElseThrow();
    }

    protected void assertPersistedCriseToMatchAllProperties(Crise expectedCrise) {
        assertCriseAllPropertiesEquals(expectedCrise, getPersistedCrise(expectedCrise));
    }

    protected void assertPersistedCriseToMatchUpdatableProperties(Crise expectedCrise) {
        assertCriseAllUpdatablePropertiesEquals(expectedCrise, getPersistedCrise(expectedCrise));
    }
}
