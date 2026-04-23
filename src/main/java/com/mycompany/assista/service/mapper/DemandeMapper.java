package com.mycompany.assista.service.mapper;

import com.mycompany.assista.domain.Crise;
import com.mycompany.assista.domain.Demande;
import com.mycompany.assista.domain.Offre;
import com.mycompany.assista.domain.User;
import com.mycompany.assista.service.dto.CriseDTO;
import com.mycompany.assista.service.dto.DemandeDTO;
import com.mycompany.assista.service.dto.OffreDTO;
import com.mycompany.assista.service.dto.UserDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Demande} and its DTO {@link DemandeDTO}.
 */
@Mapper(componentModel = "spring")
public interface DemandeMapper extends EntityMapper<DemandeDTO, Demande> {
    @Mapping(target = "sinistre", source = "sinistre", qualifiedByName = "userLogin")
    @Mapping(target = "crise", source = "crise", qualifiedByName = "criseTitre")
    @Mapping(target = "offreses", source = "offreses", qualifiedByName = "offreIdSet")
    DemandeDTO toDto(Demande s);

    @Mapping(target = "offreses", ignore = true)
    @Mapping(target = "removeOffres", ignore = true)
    Demande toEntity(DemandeDTO demandeDTO);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("criseTitre")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "titre", source = "titre")
    CriseDTO toDtoCriseTitre(Crise crise);

    @Named("offreId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OffreDTO toDtoOffreId(Offre offre);

    @Named("offreIdSet")
    default Set<OffreDTO> toDtoOffreIdSet(Set<Offre> offre) {
        return offre.stream().map(this::toDtoOffreId).collect(Collectors.toSet());
    }
}
