package org.challenge.userservice.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("users")
@Getter
@Setter
@AllArgsConstructor
public class UserEntity {

    @Id
    private Long id;

    @Column("document_number")
    private String documentNumber;

    @Column("full_name")
    private String fullName;

    private UserStatus status;

    @Column("created_at")
    private Instant createdAt;

    public UserEntity() {
    }


}
