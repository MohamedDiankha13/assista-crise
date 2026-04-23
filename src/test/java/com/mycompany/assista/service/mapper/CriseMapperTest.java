package com.mycompany.assista.service.mapper;

import static com.mycompany.assista.domain.CriseAsserts.*;
import static com.mycompany.assista.domain.CriseTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CriseMapperTest {

    private CriseMapper criseMapper;

    @BeforeEach
    void setUp() {
        criseMapper = new CriseMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getCriseSample1();
        var actual = criseMapper.toEntity(criseMapper.toDto(expected));
        assertCriseAllPropertiesEquals(expected, actual);
    }
}
