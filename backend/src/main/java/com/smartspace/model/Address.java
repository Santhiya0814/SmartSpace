package com.smartspace.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Embedded sub-document representing a physical address.
 *
 * <p>This class is <strong>not</strong> a top-level MongoDB document.
 * It is designed to be embedded within other documents such as {@link User}.</p>
 *
 * @author SmartSpace AI
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Address {

    /** City name. */
    private String city;

    /** State or province name. */
    private String state;

    /** Postal / PIN code. */
    private String pincode;
}
