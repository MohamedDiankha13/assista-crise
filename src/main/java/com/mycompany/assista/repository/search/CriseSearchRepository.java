package com.mycompany.assista.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.assista.domain.Crise;
import com.mycompany.assista.repository.CriseRepository;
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
 * Spring Data Elasticsearch repository for the {@link Crise} entity.
 */
public interface CriseSearchRepository extends ElasticsearchRepository<Crise, Long>, CriseSearchRepositoryInternal {}

interface CriseSearchRepositoryInternal {
    Page<Crise> search(String query, Pageable pageable);

    Page<Crise> search(Query query);

    @Async
    void index(Crise entity);

    @Async
    void deleteFromIndexById(Long id);
}

class CriseSearchRepositoryInternalImpl implements CriseSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final CriseRepository repository;

    CriseSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, CriseRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<Crise> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<Crise> search(Query query) {
        SearchHits<Crise> searchHits = elasticsearchTemplate.search(query, Crise.class);
        List<Crise> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(Crise entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), Crise.class);
    }
}
