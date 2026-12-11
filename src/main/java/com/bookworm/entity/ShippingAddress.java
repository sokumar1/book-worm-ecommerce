package com.bookworm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Shipping address snapshot embedded in an order. */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class ShippingAddress {

    @Column(name = "shipping_full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "shipping_line1", nullable = false, length = 200)
    private String line1;

    @Column(name = "shipping_line2", length = 200)
    private String line2;

    @Column(name = "shipping_city", nullable = false, length = 100)
    private String city;

    @Column(name = "shipping_state", nullable = false, length = 100)
    private String state;

    @Column(name = "shipping_postal_code", nullable = false, length = 20)
    private String postalCode;

    @Column(name = "shipping_country", nullable = false, length = 2)
    private String country;

    @Column(name = "shipping_phone", length = 20)
    private String phone;
}
