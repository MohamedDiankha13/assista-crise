package com.mycompany.assista.service;

import com.mycompany.assista.domain.*; // for static metamodels
import com.mycompany.assista.domain.Information;
import com.mycompany.assista.repository.InformationRepository;
import com.mycompany.assista.repository.search.InformationSearchRepository;
import com.mycompany.assista.service.criteria.InformationCriteria;
import com.mycompany.assista.service.dto.InformationDTO;
import com.mycompany.assista.service.mapper.InformationMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Information} entities in the database.
 * The main input is a {@link InformationCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link InformationDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class InformationQueryService extends QueryService<Information> {

    private static final Logger LOG = LoggerFactory.getLogger(InformationQueryService.class);

    private final InformationRepository informationRepository;

    private final InformationMapper informationMapper;

    private final InformationSearchRepository informationSearchRepository;

    public InformationQueryService(
        InformationRepository informationRepository,
        InformationMapper informationMapper,
        InformationSearchRepository informationSearchRepository
    ) {
        this.informationRepository = informationRepository;
        this.informationMapper = informationMapper;
        this.informationSearchRepository = informationSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link InformationDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<InformationDTO> findByCriteria(InformationCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Information> specification = createSpecification(criteria);
        return informationRepository.findAll(specification, page).map(informationMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(InformationCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Information> specification = createSpecification(criteria);
        return informationRepository.count(specification);
    }

    /**
     * Function to convert {@link InformationCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Information> createSpecification(InformationCriteria criteria) {
        Specification<Information> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                buildRangeSpecification(criteria.getId(), Information_.id),
                buildStringSpecification(criteria.getTitre(), Information_.titre),
                buildRangeSpecification(criteria.getDatePublication(), Information_.datePublication),
                buildRangeSpecification(criteria.getDateMiseAJour(), Information_.dateMiseAJour),
                buildSpecification(criteria.getArchivee(), Information_.archivee),
                buildSpecification(criteria.getCriseId(), root -> root.join(Information_.crise, JoinType.LEFT).get(Crise_.id)),
                buildSpecification(criteria.getAuteurId(), root -> root.join(Information_.auteur, JoinType.LEFT).get(User_.id))
            );
        }
        return specification;
    }
}
