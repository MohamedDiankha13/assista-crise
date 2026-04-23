package com.mycompany.assista.domain;

import static com.mycompany.assista.domain.CriseTestSamples.*;
import static com.mycompany.assista.domain.DemandeTestSamples.*;
import static com.mycompany.assista.domain.OffreTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.assista.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DemandeTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Demande.class);
        Demande demande1 = getDemandeSample1();
        Demande demande2 = new Demande();
        assertThat(demande1).isNotEqualTo(demande2);

        demande2.setId(demande1.getId());
        assertThat(demande1).isEqualTo(demande2);

        demande2 = getDemandeSample2();
        assertThat(demande1).isNotEqualTo(demande2);
    }

    @Test
    void criseTest() {
        Demande demande = getDemandeRandomSampleGenerator();
        Crise criseBack = getCriseRandomSampleGenerator();

        demande.setCrise(criseBack);
        assertThat(demande.getCrise()).isEqualTo(criseBack);

        demande.crise(null);
        assertThat(demande.getCrise()).isNull();
    }

    @Test
    void offresTest() {
        Demande demande = getDemandeRandomSampleGenerator();
        Offre offreBack = getOffreRandomSampleGenerator();

        demande.addOffres(offreBack);
        assertThat(demande.getOffreses()).containsOnly(offreBack);
        assertThat(offreBack.getDemandeses()).containsOnly(demande);

        demande.removeOffres(offreBack);
        assertThat(demande.getOffreses()).doesNotContain(offreBack);
        assertThat(offreBack.getDemandeses()).doesNotContain(demande);

        demande.offreses(new HashSet<>(Set.of(offreBack)));
        assertThat(demande.getOffreses()).containsOnly(offreBack);
        assertThat(offreBack.getDemandeses()).containsOnly(demande);

        demande.setOffreses(new HashSet<>());
        assertThat(demande.getOffreses()).doesNotContain(offreBack);
        assertThat(offreBack.getDemandeses()).doesNotContain(demande);
    }
}
