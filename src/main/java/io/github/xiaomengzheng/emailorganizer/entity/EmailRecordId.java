package io.github.xiaomengzheng.emailorganizer.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmailRecordId implements Serializable {
    private String gmailId;
    private String userEmail;
}
