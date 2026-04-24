package com.mycompany.assista.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.assista.domain.Information;
import com.mycompany.assista.repository.InformationRepository;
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
 * Spring Data Elasticsearch repository for the {@link Information} entity.
 */
public interface InformationSearchRepository extends ElasticsearchRepository<Information, Long>, InformationSearchRepositoryInternal {}

interface InformationSearchRepositoryInternal {
    Page<Information> search(String query, Pageable pageable);

    Page<Information> search(Query query);

    @Async
    void index(Information entity);

    @Async
    void deleteFromIndexById(Long id);
}

class InformationSearchRepositoryInternalImpl implements InformationSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final InformationRepository repository;

    InformationSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, InformationRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<Information> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<Information> search(Query query) {
        SearchHits<Information> searchHits = elasticsearchTemplate.search(query, Information.class);
        List<Information> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(Information entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), Information.class);
    }
}
