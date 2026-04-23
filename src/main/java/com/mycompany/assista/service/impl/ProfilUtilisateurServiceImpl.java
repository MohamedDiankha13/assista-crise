package com.mycompany.assista.service.impl;

import com.mycompany.assista.domain.ProfilUtilisateur;
import com.mycompany.assista.repository.ProfilUtilisateurRepository;
import com.mycompany.assista.service.ProfilUtilisateurService;
import com.mycompany.assista.service.dto.ProfilUtilisateurDTO;
import com.mycompany.assista.service.mapper.ProfilUtilisateurMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.assista.domain.ProfilUtilisateur}.
 */
@Service
@Transactional
public class ProfilUtilisateurServiceImpl implements ProfilUtilisateurService {

    private static final Logger LOG = LoggerFactory.getLogger(ProfilUtilisateurServiceImpl.class);

    private final ProfilUtilisateurRepository profilUtilisateurRepository;

    private final ProfilUtilisateurMapper profilUtilisateurMapper;

    public ProfilUtilisateurServiceImpl(
        ProfilUtilisateurRepository profilUtilisateurRepository,
        ProfilUtilisateurMapper profilUtilisateurMapper
    ) {
        this.profilUtilisateurRepository = profilUtilisateurRepository;
        this.profilUtilisateurMapper = profilUtilisateurMapper;
    }

    @Override
    public ProfilUtilisateurDTO save(ProfilUtilisateurDTO profilUtilisateurDTO) {
        LOG.debug("Request to save ProfilUtilisateur : {}", profilUtilisateurDTO);
        ProfilUtilisateur profilUtilisateur = profilUtilisateurMapper.toEntity(profilUtilisateurDTO);
        profilUtilisateur = profilUtilisateurRepository.save(profilUtilisateur);
        return profilUtilisateurMapper.toDto(profilUtilisateur);
    }

    @Override
    public ProfilUtilisateurDTO update(ProfilUtilisateurDTO profilUtilisateurDTO) {
        LOG.debug("Request to update ProfilUtilisateur : {}", profilUtilisateurDTO);
        ProfilUtilisateur profilUtilisateur = profilUtilisateurMapper.toEntity(profilUtilisateurDTO);
        profilUtilisateur = profilUtilisateurRepository.save(profilUtilisateur);
        return profilUtilisateurMapper.toDto(profilUtilisateur);
    }

    @Override
    public Optional<ProfilUtilisateurDTO> partialUpdate(ProfilUtilisateurDTO profilUtilisateurDTO) {
        LOG.debug("Request to partially update ProfilUtilisateur : {}", profilUtilisateurDTO);

        return profilUtilisateurRepository
            .findById(profilUtilisateurDTO.getId())
            .map(existingProfilUtilisateur -> {
                profilUtilisateurMapper.partialUpdate(existingProfilUtilisateur, profilUtilisateurDTO);

                return existingProfilUtilisateur;
            })
            .map(profilUtilisateurRepository::save)
            .map(profilUtilisateurMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfilUtilisateurDTO> findAll() {
        LOG.debug("Request to get all ProfilUtilisateurs");
        return profilUtilisateurRepository
            .findAll()
            .stream()
            .map(profilUtilisateurMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    public Page<ProfilUtilisateurDTO> findAllWithEagerRelationships(Pageable pageable) {
        return profilUtilisateurRepository.findAllWithEagerRelationships(pageable).map(profilUtilisateurMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProfilUtilisateurDTO> findOne(Long id) {
        LOG.debug("Request to get ProfilUtilisateur : {}", id);
        return profilUtilisateurRepository.findOneWithEagerRelationships(id).map(profilUtilisateurMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete ProfilUtilisateur : {}", id);
        profilUtilisateurRepository.deleteById(id);
    }
}
