package com.mycompany.assista.service.mapper;

import com.mycompany.assista.domain.Crise;
import com.mycompany.assista.domain.User;
import com.mycompany.assista.service.dto.CriseDTO;
import com.mycompany.assista.service.dto.UserDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Crise} and its DTO {@link CriseDTO}.
 */
@Mapper(componentModel = "spring")
public interface CriseMapper extends EntityMapper<CriseDTO, Crise> {
    @Mapping(target = "declarant", source = "declarant", qualifiedByName = "userLogin")
    @Mapping(target = "sinistreses", source = "sinistreses", qualifiedByName = "userLoginSet")
    CriseDTO toDto(Crise s);

    @Mapping(target = "removeSinistres", ignore = true)
    Crise toEntity(CriseDTO criseDTO);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("userLoginSet")
    default Set<UserDTO> toDtoUserLoginSet(Set<User> user) {
        return user.stream().map(this::toDtoUserLogin).collect(Collectors.toSet());
    }
}
