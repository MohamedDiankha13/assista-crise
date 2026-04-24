package com.mycompany.assista.service.impl;

import com.mycompany.assista.domain.Crise;
import com.mycompany.assista.repository.CriseRepository;
import com.mycompany.assista.repository.search.CriseSearchRepository;
import com.mycompany.assista.service.CriseService;
import com.mycompany.assista.service.dto.CriseDTO;
import com.mycompany.assista.service.mapper.CriseMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.assista.domain.Crise}.
 */
@Service
@Transactional
public class CriseServiceImpl implements CriseService {

    private static final Logger LOG = LoggerFactory.getLogger(CriseServiceImpl.class);

    private final CriseRepository criseRepository;

    private final CriseMapper criseMapper;

    private final CriseSearchRepository criseSearchRepository;

    public CriseServiceImpl(CriseRepository criseRepository, CriseMapper criseMapper, CriseSearchRepository criseSearchRepository) {
        this.criseRepository = criseRepository;
        this.criseMapper = criseMapper;
        this.criseSearchRepository = criseSearchRepository;
    }

    @Override
    public CriseDTO save(CriseDTO criseDTO) {
        LOG.debug("Request to save Crise : {}", criseDTO);
        Crise crise = criseMapper.toEntity(criseDTO);
        crise = criseRepository.save(crise);
        criseSearchRepository.index(crise);
        return criseMapper.toDto(crise);
    }

    @Override
    public CriseDTO update(CriseDTO criseDTO) {
        LOG.debug("Request to update Crise : {}", criseDTO);
        Crise crise = criseMapper.toEntity(criseDTO);
        crise = criseRepository.save(crise);
        criseSearchRepository.index(crise);
        return criseMapper.toDto(crise);
    }

    @Override
    public Optional<CriseDTO> partialUpdate(CriseDTO criseDTO) {
        LOG.debug("Request to partially update Crise : {}", criseDTO);

        return criseRepository
            .findById(criseDTO.getId())
            .map(existingCrise -> {
                criseMapper.partialUpdate(existingCrise, criseDTO);

                return existingCrise;
            })
            .map(criseRepository::save)
            .map(savedCrise -> {
                criseSearchRepository.index(savedCrise);
                return savedCrise;
            })
            .map(criseMapper::toDto);
    }

    public Page<CriseDTO> findAllWithEagerRelationships(Pageable pageable) {
        return criseRepository.findAllWithEagerRelationships(pageable).map(criseMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CriseDTO> findOne(Long id) {
        LOG.debug("Request to get Crise : {}", id);
        return criseRepository.findOneWithEagerRelationships(id).map(criseMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Crise : {}", id);
        criseRepository.deleteById(id);
        criseSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CriseDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Crises for query {}", query);
        return criseSearchRepository.search(query, pageable).map(criseMapper::toDto);
    }
}
