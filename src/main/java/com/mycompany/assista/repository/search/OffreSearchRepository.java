package com.mycompany.assista.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.assista.domain.Offre;
import com.mycompany.assista.repository.OffreRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;

/**
 * Spring Data Elasticsearch repository for the {@link Offre} entity.
 */
public interface OffreSearchRepository extends ElasticsearchRepository<Offre, Long>, OffreSearchRepositoryInternal {}

interface OffreSearchRepositoryInternal {
    Page<Offre> search(String query, Pageable pageable);

    Page<Offre> search(Query query);

    @Async
    void index(Offre entity);

    @Async
    void deleteFromIndexById(Long id);
}

class OffreSearchRepositoryInternalImpl implements OffreSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final OffreRepository repository;

    OffreSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, OffreRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<Offre> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<Offre> search(Query query) {
        SearchHits<Offre> searchHits = elasticsearchTemplate.search(query, Offre.class);
        List<Offre> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(Offre entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), Offre.class);
    }
}
