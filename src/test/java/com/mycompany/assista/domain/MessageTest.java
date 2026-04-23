package com.mycompany.assista.domain;

import static com.mycompany.assista.domain.DemandeTestSamples.*;
import static com.mycompany.assista.domain.MessageTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.assista.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class MessageTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Message.class);
        Message message1 = getMessageSample1();
        Message message2 = new Message();
        assertThat(message1).isNotEqualTo(message2);

        message2.setId(message1.getId());
        assertThat(message1).isEqualTo(message2);

        message2 = getMessageSample2();
        assertThat(message1).isNotEqualTo(message2);
    }

    @Test
    void demandeTest() {
        Message message = getMessageRandomSampleGenerator();
        Demande demandeBack = getDemandeRandomSampleGenerator();

        message.setDemande(demandeBack);
        assertThat(message.getDemande()).isEqualTo(demandeBack);

        message.demande(null);
        assertThat(message.getDemande()).isNull();
    }
}
