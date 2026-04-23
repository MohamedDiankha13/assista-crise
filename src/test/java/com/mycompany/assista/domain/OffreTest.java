package com.mycompany.assista.domain;

import static com.mycompany.assista.domain.CriseTestSamples.*;
import static com.mycompany.assista.domain.DemandeTestSamples.*;
import static com.mycompany.assista.domain.OffreTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.assista.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class OffreTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Offre.class);
        Offre offre1 = getOffreSample1();
        Offre offre2 = new Offre();
        assertThat(offre1).isNotEqualTo(offre2);

        offre2.setId(offre1.getId());
        assertThat(offre1).isEqualTo(offre2);

        offre2 = getOffreSample2();
        assertThat(offre1).isNotEqualTo(offre2);
    }

    @Test
    void criseTest() {
        Offre offre = getOffreRandomSampleGenerator();
        Crise criseBack = getCriseRandomSampleGenerator();

        offre.setCrise(criseBack);
        assertThat(offre.getCrise()).isEqualTo(criseBack);

        offre.crise(null);
        assertThat(offre.getCrise()).isNull();
    }

    @Test
    void demandesTest() {
        Offre offre = getOffreRandomSampleGenerator();
        Demande demandeBack = getDemandeRandomSampleGenerator();

        offre.addDemandes(demandeBack);
        assertThat(offre.getDemandeses()).containsOnly(demandeBack);

        offre.removeDemandes(demandeBack);
        assertThat(offre.getDemandeses()).doesNotContain(demandeBack);

        offre.demandeses(new HashSet<>(Set.of(demandeBack)));
        assertThat(offre.getDemandeses()).containsOnly(demandeBack);

        offre.setDemandeses(new HashSet<>());
        assertThat(offre.getDemandeses()).doesNotContain(demandeBack);
    }
}
