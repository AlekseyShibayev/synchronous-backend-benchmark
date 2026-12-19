package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.repository;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.entity.BenchmarkRun;
import java.time.Instant;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BenchmarkRunRepository extends JpaRepository<BenchmarkRun, Long> {

    Slice<BenchmarkRun> findByProtocolOrderByCreatedAtDescIdDesc(String protocol, Pageable pageable);

    @Query("""
            select r from BenchmarkRun r
            where r.protocol = :protocol
              and (r.createdAt < :createdAt or (r.createdAt = :createdAt and r.id < :id))
            order by r.createdAt desc, r.id desc
            """)
    Slice<BenchmarkRun> findHistoryBefore(@Param("protocol") String protocol,
                                          @Param("createdAt") Instant createdAt,
                                          @Param("id") Long id,
                                          Pageable pageable);
}
