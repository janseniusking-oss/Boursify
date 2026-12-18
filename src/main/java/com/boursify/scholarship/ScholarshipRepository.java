package com.boursify.scholarship;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ScholarshipRepository extends JpaRepository<Scholarship, Long>, JpaSpecificationExecutor<Scholarship> {

    Optional<Scholarship> findByIdAndStatusIn(Long id, List<ScholarshipStatus> statuses);

    List<Scholarship> findAllByStatusAndDeadlineBefore(ScholarshipStatus status, LocalDate deadline);
}
