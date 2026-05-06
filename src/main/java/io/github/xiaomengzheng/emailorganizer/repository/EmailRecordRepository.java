package io.github.xiaomengzheng.emailorganizer.repository;

import io.github.xiaomengzheng.emailorganizer.entity.EmailCategory;
import io.github.xiaomengzheng.emailorganizer.entity.EmailRecord;
import io.github.xiaomengzheng.emailorganizer.entity.EmailRecordId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmailRecordRepository extends JpaRepository<EmailRecord, EmailRecordId> {

    boolean existsByGmailIdAndUserEmail(String gmailId, String userEmail);

    Optional<EmailRecord> findByGmailIdAndUserEmail(String gmailId, String userEmail);

    List<EmailRecord> findByUserEmailAndDeletedFalseAndCategoryOrderByReceivedAtDesc(
            String userEmail, EmailCategory category);

    List<EmailRecord> findByUserEmailAndDeletedFalseOrderByReceivedAtDesc(String userEmail);

    void deleteByUserEmailAndDeletedTrue(String userEmail);
}
