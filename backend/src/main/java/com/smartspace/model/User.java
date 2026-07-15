package com.smartspace.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * MongoDB document representing a registered application user.
 *
 * <p>Stored in the {@code users} collection. Each user has a unique email
 * address enforced via a MongoDB unique index.</p>
 *
 * <p>The embedded {@link Address} sub-document captures the user's
 * residential address without requiring a separate collection.</p>
 *
 * @author SmartSpace AI
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User {

    /** MongoDB-generated unique identifier. */
    @Id
    private String id;

    /** Full name of the user. */
    private String name;

    /** Email address (unique across all users). */
    @Indexed(unique = true)
    private String email;

    /** Hashed password. */
    private String password;

    /** Role assigned to this user. Defaults to {@code "USER"}. */
    @Builder.Default
    private String role = "USER";

    /** URL or path to the user's profile image. */
    private String profileImage;

    /** Contact phone number. */
    private String phone;

    /** Embedded residential address. */
    private Address address;

    /** Whether the user prefers dark-mode UI. Defaults to {@code false}. */
    @Builder.Default
    private boolean darkMode = false;

    /** Timestamp when this document was first created. */
    @CreatedDate
    private LocalDateTime createdAt;

    /** Timestamp when this document was last modified. */
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
