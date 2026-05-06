package io.github.xiaomengzheng.emailorganizer.service;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.ListMessagesResponse;
import com.google.api.services.gmail.model.Message;
import io.github.xiaomengzheng.emailorganizer.entity.EmailCategory;
import io.github.xiaomengzheng.emailorganizer.entity.EmailRecord;
import io.github.xiaomengzheng.emailorganizer.repository.EmailRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class GmailService {

    private final OAuth2AuthorizedClientManager authorizedClientManager;
    private final EmailCategorizationService categorizationService;
    private final EmailRecordRepository emailRecordRepository;

    public List<EmailRecord> fetchAndCategorize(OAuth2AuthenticationToken auth, int maxResults) {
        String accessToken = getAccessToken(auth);
        String userEmail = auth.getPrincipal().getAttribute("email");

        try {
            Gmail gmail = buildGmailClient(accessToken);
            ListMessagesResponse response = gmail.users().messages()
                    .list("me")
                    .setMaxResults((long) maxResults)
                    .setQ("newer_than:1d")
                    .execute();

            if (response.getMessages() == null) return List.of();

            List<EmailRecord> results = new ArrayList<>();
            for (Message ref : response.getMessages()) {
                if (emailRecordRepository.existsByGmailIdAndUserEmail(ref.getId(), userEmail)) {
                    emailRecordRepository.findByGmailIdAndUserEmail(ref.getId(), userEmail)
                            .ifPresent(results::add);
                    continue;
                }
                try {
                    Message msg = gmail.users().messages()
                            .get("me", ref.getId())
                            .setFormat("metadata")
                            .setMetadataHeaders(List.of("Subject", "From", "Date"))
                            .execute();
                    EmailRecord record = toEmailRecord(msg, userEmail);
                    record.setCategory(categorizationService.categorize(msg.getLabelIds()));
                    emailRecordRepository.save(record);
                    results.add(record);
                } catch (IOException e) {
                    log.warn("Skipping message {}: {}", ref.getId(), e.getMessage());
                }
            }
            return results;
        } catch (IOException | GeneralSecurityException e) {
            log.error("Failed to fetch Gmail messages", e);
            return List.of();
        }
    }

    public List<EmailRecord> getCachedEmails(String userEmail, EmailCategory category) {
        return emailRecordRepository
                .findByUserEmailAndDeletedFalseAndCategoryOrderByReceivedAtDesc(userEmail, category);
    }

    public void trashEmail(String gmailId, OAuth2AuthenticationToken auth) {
        String userEmail = auth.getPrincipal().getAttribute("email");
        try {
            Gmail gmail = buildGmailClient(getAccessToken(auth));
            gmail.users().messages().trash("me", gmailId).execute();
            emailRecordRepository.findByGmailIdAndUserEmail(gmailId, userEmail).ifPresent(r -> {
                r.setDeleted(true);
                emailRecordRepository.save(r);
            });
        } catch (IOException | GeneralSecurityException e) {
            log.error("Failed to trash message {}", gmailId, e);
        }
    }

    public void trashAll(List<EmailRecord> emails, OAuth2AuthenticationToken auth) {
        emails.forEach(e -> trashEmail(e.getGmailId(), auth));
    }

    private String getAccessToken(OAuth2AuthenticationToken auth) {
        OAuth2AuthorizeRequest request = OAuth2AuthorizeRequest
                .withClientRegistrationId(auth.getAuthorizedClientRegistrationId())
                .principal(auth)
                .build();
        OAuth2AuthorizedClient client = authorizedClientManager.authorize(request);
        if (client == null || client.getAccessToken() == null) {
            throw new IllegalStateException("Could not acquire OAuth2 access token");
        }
        return client.getAccessToken().getTokenValue();
    }

    private Gmail buildGmailClient(String accessToken) throws GeneralSecurityException, IOException {
        return new Gmail.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                req -> req.getHeaders().setAuthorization("Bearer " + accessToken))
                .setApplicationName("Email Organizer")
                .build();
    }

    private EmailRecord toEmailRecord(Message msg, String userEmail) {
        Map<String, String> headers = msg.getPayload().getHeaders().stream()
                .collect(Collectors.toMap(h -> h.getName(), h -> h.getValue(), (a, b) -> a));

        String from = headers.getOrDefault("From", "Unknown");
        String subject = headers.getOrDefault("Subject", "(No Subject)");
        long internalDate = msg.getInternalDate() != null ? msg.getInternalDate() : System.currentTimeMillis();

        return EmailRecord.builder()
                .gmailId(msg.getId())
                .subject(subject)
                .sender(extractName(from))
                .senderEmail(extractEmail(from))
                .snippet(msg.getSnippet())
                .receivedAt(LocalDateTime.ofInstant(Instant.ofEpochMilli(internalDate), ZoneId.systemDefault()))
                .userEmail(userEmail)
                .deleted(false)
                .build();
    }

    private String extractName(String from) {
        int bracket = from.indexOf('<');
        return bracket > 0 ? from.substring(0, bracket).trim().replace("\"", "") : from;
    }

    private String extractEmail(String from) {
        int start = from.indexOf('<');
        int end = from.indexOf('>');
        return (start >= 0 && end > start) ? from.substring(start + 1, end) : from;
    }
}
