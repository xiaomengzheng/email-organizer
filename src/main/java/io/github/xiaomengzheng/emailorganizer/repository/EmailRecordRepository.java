package io.github.xiaomengzheng.emailorganizer.repository;

import io.github.xiaomengzheng.emailorganizer.entity.EmailCategory;
import io.github.xiaomengzheng.emailorganizer.entity.EmailRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailRecordRepository extends JpaRepository<EmailRecord, String> {

    List<EmailRecord> findByUserEmailAndDeletedFalseAndCategoryOrderByReceivedAtDesc(
            String userEmail, EmailCategory category);

    List<EmailRecord> findByUserEmailAndDeletedFalseOrderByReceivedAtDesc(String userEmail);

    void deleteByUserEmailAndDeletedTrue(String userEmail);
}
