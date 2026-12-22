package com.ShopSphere.ecommerce.repository;

import com.ShopSphere.ecommerce.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findAllByUser_Email(String email);
    Optional<Address> findByIdAndUser_Email(Long id, String email);
}
