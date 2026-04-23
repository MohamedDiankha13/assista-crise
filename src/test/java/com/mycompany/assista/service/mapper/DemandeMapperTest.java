package com.mycompany.assista.service.mapper;

import static com.mycompany.assista.domain.DemandeAsserts.*;
import static com.mycompany.assista.domain.DemandeTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DemandeMapperTest {

    private DemandeMapper demandeMapper;

    @BeforeEach
    void setUp() {
        demandeMapper = new DemandeMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDemandeSample1();
        var actual = demandeMapper.toEntity(demandeMapper.toDto(expected));
        assertDemandeAllPropertiesEquals(expected, actual);
    }
}
