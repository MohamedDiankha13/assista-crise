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
 * Mapper for the entity {@link Offre} and its DTO {@link OffreDTO}.
 */
@Mapper(componentModel = "spring")
public interface OffreMapper extends EntityMapper<OffreDTO, Offre> {
    @Mapping(target = "citoyen", source = "citoyen", qualifiedByName = "userLogin")
    @Mapping(target = "crise", source = "crise", qualifiedByName = "criseTitre")
    @Mapping(target = "demandeses", source = "demandeses", qualifiedByName = "demandeTitreSet")
    OffreDTO toDto(Offre s);

    @Mapping(target = "removeDemandes", ignore = true)
    Offre toEntity(OffreDTO offreDTO);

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

    @Named("demandeTitre")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "titre", source = "titre")
    DemandeDTO toDtoDemandeTitre(Demande demande);

    @Named("demandeTitreSet")
    default Set<DemandeDTO> toDtoDemandeTitreSet(Set<Demande> demande) {
        return demande.stream().map(this::toDtoDemandeTitre).collect(Collectors.toSet());
    }
}
