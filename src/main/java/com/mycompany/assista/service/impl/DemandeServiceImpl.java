package com.mycompany.assista.service.impl;

import com.mycompany.assista.domain.Demande;
import com.mycompany.assista.repository.DemandeRepository;
import com.mycompany.assista.repository.search.DemandeSearchRepository;
import com.mycompany.assista.service.DemandeService;
import com.mycompany.assista.service.dto.DemandeDTO;
import com.mycompany.assista.service.mapper.DemandeMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.assista.domain.Demande}.
 */
@Service
@Transactional
public class DemandeServiceImpl implements DemandeService {

    private static final Logger LOG = LoggerFactory.getLogger(DemandeServiceImpl.class);

    private final DemandeRepository demandeRepository;

    private final DemandeMapper demandeMapper;

    private final DemandeSearchRepository demandeSearchRepository;

    public DemandeServiceImpl(
        DemandeRepository demandeRepository,
        DemandeMapper demandeMapper,
        DemandeSearchRepository demandeSearchRepository
    ) {
        this.demandeRepository = demandeRepository;
        this.demandeMapper = demandeMapper;
        this.demandeSearchRepository = demandeSearchRepository;
    }

    @Override
    public DemandeDTO save(DemandeDTO demandeDTO) {
        LOG.debug("Request to save Demande : {}", demandeDTO);
        Demande demande = demandeMapper.toEntity(demandeDTO);
        demande = demandeRepository.save(demande);
        demandeSearchRepository.index(demande);
        return demandeMapper.toDto(demande);
    }

    @Override
    public DemandeDTO update(DemandeDTO demandeDTO) {
        LOG.debug("Request to update Demande : {}", demandeDTO);
        Demande demande = demandeMapper.toEntity(demandeDTO);
        demande = demandeRepository.save(demande);
        demandeSearchRepository.index(demande);
        return demandeMapper.toDto(demande);
    }

    @Override
    public Optional<DemandeDTO> partialUpdate(DemandeDTO demandeDTO) {
        LOG.debug("Request to partially update Demande : {}", demandeDTO);

        return demandeRepository
            .findById(demandeDTO.getId())
            .map(existingDemande -> {
                demandeMapper.partialUpdate(existingDemande, demandeDTO);

                return existingDemande;
            })
            .map(demandeRepository::save)
            .map(savedDemande -> {
                demandeSearchRepository.index(savedDemande);
                return savedDemande;
            })
            .map(demandeMapper::toDto);
    }

    public Page<DemandeDTO> findAllWithEagerRelationships(Pageable pageable) {
        return demandeRepository.findAllWithEagerRelationships(pageable).map(demandeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DemandeDTO> findOne(Long id) {
        LOG.debug("Request to get Demande : {}", id);
        return demandeRepository.findOneWithEagerRelationships(id).map(demandeMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Demande : {}", id);
        demandeRepository.deleteById(id);
        demandeSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DemandeDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Demandes for query {}", query);
        return demandeSearchRepository.search(query, pageable).map(demandeMapper::toDto);
    }
}
