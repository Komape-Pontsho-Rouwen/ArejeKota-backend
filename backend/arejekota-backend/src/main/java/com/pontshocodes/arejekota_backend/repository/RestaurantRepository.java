package com.pontshocodes.arejekota_backend.repository;

import com.pontshocodes.arejekota_backend.entity.Restaurant;
import com.pontshocodes.arejekota_backend.entity.Vendor;
import com.pontshocodes.arejekota_backend.entity.VendorStatus; // new
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List; // new
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant,Long> {

    //Searching a restaurant table associated with the specified vendor id
    Optional<Restaurant> findByVendor(Long vendorId);
    boolean existsByVendor(Vendor vendor);

    Optional<Restaurant> findByWorkEmail(String workEmail);

    Optional<Restaurant>findByVendor(Vendor vendor);

    // new: home page, restaurants of approved and active vendors
    List<Restaurant> findByVendorStatusAndVendorActiveTrue(VendorStatus status);

    // new: one restaurant page, same rule
    Optional<Restaurant> findByIdAndVendorStatusAndVendorActiveTrue(Long id, VendorStatus status);
}