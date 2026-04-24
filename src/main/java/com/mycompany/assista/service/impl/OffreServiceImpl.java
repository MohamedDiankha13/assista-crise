package com.mycompany.assista.service.impl;

import com.mycompany.assista.domain.Offre;
import com.mycompany.assista.repository.OffreRepository;
import com.mycompany.assista.repository.search.OffreSearchRepository;
import com.mycompany.assista.service.OffreService;
import com.mycompany.assista.service.dto.OffreDTO;
import com.mycompany.assista.service.mapper.OffreMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.assista.domain.Offre}.
 */
@Service
@Transactional
public class OffreServiceImpl implements OffreService {

    private static final Logger LOG = LoggerFactory.getLogger(OffreServiceImpl.class);

    private final OffreRepository offreRepository;

    private final OffreMapper offreMapper;

    private final OffreSearchRepository offreSearchRepository;

    public OffreServiceImpl(OffreRepository offreRepository, OffreMapper offreMapper, OffreSearchRepository offreSearchRepository) {
        this.offreRepository = offreRepository;
        this.offreMapper = offreMapper;
        this.offreSearchRepository = offreSearchRepository;
    }

    @Override
    public OffreDTO save(OffreDTO offreDTO) {
        LOG.debug("Request to save Offre : {}", offreDTO);
        Offre offre = offreMapper.toEntity(offreDTO);
        offre = offreRepository.save(offre);
        offreSearchRepository.index(offre);
        return offreMapper.toDto(offre);
    }

    @Override
    public OffreDTO update(OffreDTO offreDTO) {
        LOG.debug("Request to update Offre : {}", offreDTO);
        Offre offre = offreMapper.toEntity(offreDTO);
        offre = offreRepository.save(offre);
        offreSearchRepository.index(offre);
        return offreMapper.toDto(offre);
    }

    @Override
    public Optional<OffreDTO> partialUpdate(OffreDTO offreDTO) {
        LOG.debug("Request to partially update Offre : {}", offreDTO);

        return offreRepository
            .findById(offreDTO.getId())
            .map(existingOffre -> {
                offreMapper.partialUpdate(existingOffre, offreDTO);

                return existingOffre;
            })
            .map(offreRepository::save)
            .map(savedOffre -> {
                offreSearchRepository.index(savedOffre);
                return savedOffre;
            })
            .map(offreMapper::toDto);
    }

    public Page<OffreDTO> findAllWithEagerRelationships(Pageable pageable) {
        return offreRepository.findAllWithEagerRelationships(pageable).map(offreMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OffreDTO> findOne(Long id) {
        LOG.debug("Request to get Offre : {}", id);
        return offreRepository.findOneWithEagerRelationships(id).map(offreMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Offre : {}", id);
        offreRepository.deleteById(id);
        offreSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OffreDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Offres for query {}", query);
        return offreSearchRepository.search(query, pageable).map(offreMapper::toDto);
    }
}
