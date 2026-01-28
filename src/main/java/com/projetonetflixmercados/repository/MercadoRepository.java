package com.projetonetflixmercados.repository;

import com.projetonetflixmercados.entity.Mercado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository para a entidade Mercado.
 */
@Repository
public interface MercadoRepository extends JpaRepository<Mercado, Long> {

    Page<Mercado> findByActiveAndApproved(Boolean active, Boolean approved, Pageable pageable);

    Page<Mercado> findByActiveAndApprovedAndDeleted(Boolean active, Boolean approved, Boolean deleted, Pageable pageable);

    java.util.List<Mercado> findByActiveAndApprovedAndDeleted(Boolean active, Boolean approved, Boolean deleted);

    Page<Mercado> findByUserId(Long userId, Pageable pageable);

    Page<Mercado> findByUserIdAndDeleted(Long userId, Boolean deleted, Pageable pageable);

    Optional<Mercado> findByIdAndActive(Long id, Boolean active);

    @Query(value = "SELECT * FROM mercados m WHERE " +
            "m.active = true AND m.approved = true AND " +
            "ST_DWithin(ST_MakePoint(m.longitude, m.latitude)::geography, " +
            "ST_MakePoint(?1, ?2)::geography, ?3) ORDER BY " +
            "ST_Distance(ST_MakePoint(m.longitude, m.latitude)::geography, " +
            "ST_MakePoint(?1, ?2)::geography) ASC", nativeQuery = true)
    Page<Mercado> findProximos(Double longitude, Double latitude, Integer raio, Pageable pageable);

}
