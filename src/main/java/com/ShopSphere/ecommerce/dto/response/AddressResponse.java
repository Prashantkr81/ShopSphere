package com.ShopSphere.ecommerce.dto.response;

import com.ShopSphere.ecommerce.enums.AddressType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AddressResponse {

    private Long id;
    private String fullName;
    private String phone;
    private String addressLine;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private AddressType addressType;
    private boolean defaultAddress;
}
