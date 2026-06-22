package com.suiji.repository;

import com.suiji.entity.Record;
import com.suiji.entity.RecordType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface RecordRepository extends JpaRepository<Record, Long> {

    List<Record> findByUserIdOrderByHappenedAtDesc(Long userId);

    List<Record> findByUserIdAndTypeOrderByHappenedAtDesc(Long userId, RecordType type);

    List<Record> findByUserIdAndHappenedAtBetweenOrderByHappenedAtDesc(
            Long userId, LocalDateTime start, LocalDateTime end);

    List<Record> findByUserIdAndTypeAndHappenedAtBetween(
            Long userId, RecordType type, LocalDateTime start, LocalDateTime end);
}
