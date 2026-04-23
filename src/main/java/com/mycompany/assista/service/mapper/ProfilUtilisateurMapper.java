package com.mycompany.assista.service.mapper;

import com.mycompany.assista.domain.ProfilUtilisateur;
import com.mycompany.assista.domain.User;
import com.mycompany.assista.service.dto.ProfilUtilisateurDTO;
import com.mycompany.assista.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ProfilUtilisateur} and its DTO {@link ProfilUtilisateurDTO}.
 */
@Mapper(componentModel = "spring")
public interface ProfilUtilisateurMapper extends EntityMapper<ProfilUtilisateurDTO, ProfilUtilisateur> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    ProfilUtilisateurDTO toDto(ProfilUtilisateur s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
