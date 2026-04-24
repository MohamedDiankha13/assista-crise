package com.mycompany.assista.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.assista.domain.Demande;
import com.mycompany.assista.repository.DemandeRepository;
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
 * Spring Data Elasticsearch repository for the {@link Demande} entity.
 */
public interface DemandeSearchRepository extends ElasticsearchRepository<Demande, Long>, DemandeSearchRepositoryInternal {}

interface DemandeSearchRepositoryInternal {
    Page<Demande> search(String query, Pageable pageable);

    Page<Demande> search(Query query);

    @Async
    void index(Demande entity);

    @Async
    void deleteFromIndexById(Long id);
}

class DemandeSearchRepositoryInternalImpl implements DemandeSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final DemandeRepository repository;

    DemandeSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, DemandeRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<Demande> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<Demande> search(Query query) {
        SearchHits<Demande> searchHits = elasticsearchTemplate.search(query, Demande.class);
        List<Demande> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(Demande entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), Demande.class);
    }
}
