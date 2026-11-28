package com.campusfix.api;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IssueRepository extends JpaRepository<Issue, Long> {
    List<Issue> findByStatusIgnoreCaseOrderByCreatedAtDesc(String status);
    List<Issue> findAllByOrderByCreatedAtDesc();
}
