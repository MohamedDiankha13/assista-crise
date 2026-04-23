package com.mycompany.assista.service.mapper;

import static com.mycompany.assista.domain.ProfilUtilisateurAsserts.*;
import static com.mycompany.assista.domain.ProfilUtilisateurTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProfilUtilisateurMapperTest {

    private ProfilUtilisateurMapper profilUtilisateurMapper;

    @BeforeEach
    void setUp() {
        profilUtilisateurMapper = new ProfilUtilisateurMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getProfilUtilisateurSample1();
        var actual = profilUtilisateurMapper.toEntity(profilUtilisateurMapper.toDto(expected));
        assertProfilUtilisateurAllPropertiesEquals(expected, actual);
    }
}
