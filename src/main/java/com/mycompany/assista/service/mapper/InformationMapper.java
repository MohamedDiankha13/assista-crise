package com.mycompany.assista.service.mapper;

import com.mycompany.assista.domain.Crise;
import com.mycompany.assista.domain.Information;
import com.mycompany.assista.domain.User;
import com.mycompany.assista.service.dto.CriseDTO;
import com.mycompany.assista.service.dto.InformationDTO;
import com.mycompany.assista.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Information} and its DTO {@link InformationDTO}.
 */
@Mapper(componentModel = "spring")
public interface InformationMapper extends EntityMapper<InformationDTO, Information> {
    @Mapping(target = "crise", source = "crise", qualifiedByName = "criseTitre")
    @Mapping(target = "auteur", source = "auteur", qualifiedByName = "userLogin")
    InformationDTO toDto(Information s);

    @Named("criseTitre")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "titre", source = "titre")
    CriseDTO toDtoCriseTitre(Crise crise);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
