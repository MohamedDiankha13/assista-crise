package com.mycompany.assista.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ProfilUtilisateurTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static ProfilUtilisateur getProfilUtilisateurSample1() {
        return new ProfilUtilisateur().id(1L).telephone("telephone1");
    }

    public static ProfilUtilisateur getProfilUtilisateurSample2() {
        return new ProfilUtilisateur().id(2L).telephone("telephone2");
    }

    public static ProfilUtilisateur getProfilUtilisateurRandomSampleGenerator() {
        return new ProfilUtilisateur().id(longCount.incrementAndGet()).telephone(UUID.randomUUID().toString());
    }
}
