package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BenchmarkRunRepository extends JpaRepository<BenchmarkRun, Long> {

    List<BenchmarkRun> findAllByOrderByCreatedAtDescIdDesc();
}
