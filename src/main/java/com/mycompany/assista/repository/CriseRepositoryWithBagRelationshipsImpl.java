package com.mycompany.assista.repository;

import com.mycompany.assista.domain.Crise;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

/**
 * Utility repository to load bag relationships based on https://vladmihalcea.com/hibernate-multiplebagfetchexception/
 */
public class CriseRepositoryWithBagRelationshipsImpl implements CriseRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String CRISES_PARAMETER = "crises";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<Crise> fetchBagRelationships(Optional<Crise> crise) {
        return crise.map(this::fetchSinistreses);
    }

    @Override
    public Page<Crise> fetchBagRelationships(Page<Crise> crises) {
        return new PageImpl<>(fetchBagRelationships(crises.getContent()), crises.getPageable(), crises.getTotalElements());
    }

    @Override
    public List<Crise> fetchBagRelationships(List<Crise> crises) {
        return Optional.of(crises).map(this::fetchSinistreses).orElse(Collections.emptyList());
    }

    Crise fetchSinistreses(Crise result) {
        return entityManager
            .createQuery("select crise from Crise crise left join fetch crise.sinistreses where crise.id = :id", Crise.class)
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<Crise> fetchSinistreses(List<Crise> crises) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, crises.size()).forEach(index -> order.put(crises.get(index).getId(), index));
        List<Crise> result = entityManager
            .createQuery("select crise from Crise crise left join fetch crise.sinistreses where crise in :crises", Crise.class)
            .setParameter(CRISES_PARAMETER, crises)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
