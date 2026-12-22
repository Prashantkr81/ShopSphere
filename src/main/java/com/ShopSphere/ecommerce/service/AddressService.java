package com.ShopSphere.ecommerce.service;


import com.ShopSphere.ecommerce.dto.request.AddressRequest;
import com.ShopSphere.ecommerce.dto.response.AddressResponse;
import com.ShopSphere.ecommerce.entity.Address;
import com.ShopSphere.ecommerce.entity.User;
import com.ShopSphere.ecommerce.mapper.AddressMapper;
import com.ShopSphere.ecommerce.repository.AddressRepository;
import com.ShopSphere.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final AddressMapper addressMapper;

    private User getUser(String email){

        return  userRepository.findByEmail(email)
                .orElseThrow(()-> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));
    }

    private Address getOwnedAddress(Long id, String email) {
        return addressRepository.findByIdAndUser_Email(id, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Address not found"
                ));
    }

    @Transactional
    public AddressResponse createAddress(
            AddressRequest request,
            String email
    ) {
        User user = getUser(email);

        Address address = addressMapper.toEntity(request);
        address.setUser(user);

        if (request.isDefaultAddress()) {
            clearDefaultAddress(email);
            address.setDefaultAddress(true);
        }

        Address saved = addressRepository.save(address);

        return addressMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> getMyAddresses(String email) {

        return addressRepository.findAllByUser_Email(email)
                .stream()
                .map(addressMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AddressResponse getAddress(
            Long id,
            String email
    ) {
        Address address = getOwnedAddress(id, email);

        return addressMapper.toResponse(address);
    }

    @Transactional
    public AddressResponse updateAddress(
            Long id,
            AddressRequest request,
            String email
    ) {
        Address address = getOwnedAddress(id, email);

        addressMapper.updateEntity(address, request);

        return addressMapper.toResponse(address);
    }

    @Transactional
    public void deleteAddress(Long id, String email) {

        Address address = getOwnedAddress(id, email);

        addressRepository.delete(address);
    }

    @Transactional
    public AddressResponse setDefaultAddress(
            Long id,
            String email
    ) {
        Address selectedAddress = getOwnedAddress(id, email);

        clearDefaultAddress(email);

        selectedAddress.setDefaultAddress(true);

        return addressMapper.toResponse(selectedAddress);
    }

    private void clearDefaultAddress(String email) {

        List<Address> addresses =
                addressRepository.findAllByUser_Email(email);

        for (Address address : addresses) {
            address.setDefaultAddress(false);
        }
    }
}
