package com.mycompany.assista.service.mapper;

import com.mycompany.assista.domain.Demande;
import com.mycompany.assista.domain.Message;
import com.mycompany.assista.domain.User;
import com.mycompany.assista.service.dto.DemandeDTO;
import com.mycompany.assista.service.dto.MessageDTO;
import com.mycompany.assista.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Message} and its DTO {@link MessageDTO}.
 */
@Mapper(componentModel = "spring")
public interface MessageMapper extends EntityMapper<MessageDTO, Message> {
    @Mapping(target = "demande", source = "demande", qualifiedByName = "demandeTitre")
    @Mapping(target = "expediteur", source = "expediteur", qualifiedByName = "userLogin")
    MessageDTO toDto(Message s);

    @Named("demandeTitre")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "titre", source = "titre")
    DemandeDTO toDtoDemandeTitre(Demande demande);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
