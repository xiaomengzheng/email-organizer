package io.github.xiaomengzheng.emailorganizer.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "email_records")
@IdClass(EmailRecordId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailRecord {

    @Id
    private String gmailId;

    @Id
    private String userEmail;

    @Column(length = 500)
    private String subject;

    private String sender;
    private String senderEmail;

    @Column(length = 2000)
    private String snippet;

    private LocalDateTime receivedAt;

    @Enumerated(EnumType.STRING)
    private EmailCategory category;

    private boolean deleted;
}
