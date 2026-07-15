package com.smartspace.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * MongoDB document representing an administrative user.
 *
 * <p>Stored in the {@code admins} collection. Admin accounts are separated
 * from regular {@link User} accounts to enforce a clear security boundary.</p>
 *
 * @author SmartSpace AI
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "admins")
public class Admin {

    /** MongoDB-generated unique identifier. */
    @Id
    private String id;

    /** Full name of the administrator. */
    private String name;

    /** Email address (unique across all admins). */
    @Indexed(unique = true)
    private String email;

    /** Hashed password. */
    private String password;

    /** Role assigned to this admin. Defaults to {@code "ADMIN"}. */
    @Builder.Default
    private String role = "ADMIN";

    /** Timestamp when this document was first created. */
    @CreatedDate
    private LocalDateTime createdAt;
}
