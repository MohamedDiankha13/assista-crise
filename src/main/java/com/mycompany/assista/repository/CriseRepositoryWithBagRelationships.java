package com.mycompany.assista.repository;

import com.mycompany.assista.domain.Crise;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;

public interface CriseRepositoryWithBagRelationships {
    Optional<Crise> fetchBagRelationships(Optional<Crise> crise);

    List<Crise> fetchBagRelationships(List<Crise> crises);

    Page<Crise> fetchBagRelationships(Page<Crise> crises);
}
