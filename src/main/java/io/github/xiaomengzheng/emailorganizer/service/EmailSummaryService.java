package io.github.xiaomengzheng.emailorganizer.service;

import io.github.xiaomengzheng.emailorganizer.entity.EmailCategory;
import io.github.xiaomengzheng.emailorganizer.entity.EmailRecord;
import io.github.xiaomengzheng.emailorganizer.repository.EmailRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailSummaryService {

    private final GmailService gmailService;
    private final EmailRecordRepository emailRecordRepository;
    private final OAuth2AuthorizedClientService authorizedClientService;

    // Runs daily at 7:00 AM
    @Scheduled(cron = "0 0 7 * * *")
    public void scheduledDailySummary() {
        log.info("Running scheduled daily email summary");
        // Actual per-user refresh happens when users open the dashboard;
        // this clears stale deleted records to keep the DB tidy.
        emailRecordRepository.findAll().stream()
                .filter(EmailRecord::isDeleted)
                .map(EmailRecord::getGmailId)
                .forEach(emailRecordRepository::deleteById);
    }

    public SummaryStats getSummaryStats(String userEmail) {
        List<EmailRecord> all = emailRecordRepository
                .findByUserEmailAndDeletedFalseOrderByReceivedAtDesc(userEmail);
        long primary = all.stream().filter(e -> e.getCategory() == EmailCategory.PRIMARY).count();
        long promotions = all.stream().filter(e -> e.getCategory() == EmailCategory.PROMOTIONS).count();
        long social = all.stream().filter(e -> e.getCategory() == EmailCategory.SOCIAL).count();
        return new SummaryStats(primary, promotions, social);
    }

    public record SummaryStats(long primary, long promotions, long social) {}
}
