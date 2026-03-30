package com.jobase.repository;

import com.jobase.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Integer> {

    // Find all active jobs
    List<Job> findByIsActiveTrue();

    @Query(value = """
            SELECT j.*, c.name as company_name
            FROM jobs j
            JOIN companies c ON c.id = j.company_id
            WHERE j.is_active = TRUE
            ORDER BY j.posted_at DESC
            """, nativeQuery = true)
    List<Object[]> findAllWithCompany();

    @Query(value = """
            SELECT j.*, c.name as company_name
            FROM jobs j
            JOIN companies c ON c.id = j.company_id
            WHERE j.is_active = TRUE
            AND j.search_vector @@ plainto_tsquery('english', :keyword)
            ORDER BY j.posted_at DESC
            LIMIT 20
            """, nativeQuery = true)
    List<Object[]> searchByKeywordWithCompany(@Param("keyword") String keyword);

    // Keyword search using full-text search
    @Query(value = """
            SELECT * FROM jobs
            WHERE is_active = TRUE
            AND search_vector @@ plainto_tsquery('english', :keyword)
            ORDER BY posted_at DESC
            LIMIT 20
            """, nativeQuery = true)
    List<Job> searchByKeyword(@Param("keyword") String keyword);

    // Semantic search using pgvector
    @Query(value = """
            SELECT * FROM jobs
            WHERE is_active = TRUE
            ORDER BY embedding <=> CAST(:embedding AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<Job> searchBySimilarity(
            @Param("embedding") String embedding,
            @Param("limit") int limit);

    // Hybrid search: keyword filter + vector ranking
    @Query(value = """
            SELECT * FROM jobs
            WHERE is_active = TRUE
            AND search_vector @@ plainto_tsquery('english', :keyword)
            ORDER BY embedding <=> CAST(:embedding AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<Job> hybridSearch(
            @Param("keyword") String keyword,
            @Param("embedding") String embedding,
            @Param("limit") int limit);
}