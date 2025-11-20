package org.task1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.task1.entity.Publication;

import java.util.List;

@Repository
public interface PublicationRepository extends JpaRepository<Publication, Long> {
    @Query("""
        SELECT p FROM Publication p
        WHERE LOWER(p.title) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
           OR LOWER(p.content) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        """)
    List<Publication> searchByText(@Param("searchTerm") String searchTerm);
}
