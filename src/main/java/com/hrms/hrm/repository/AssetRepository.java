package com.hrms.hrm.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrms.hrm.entity.Asset;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Long> {
    Optional<Asset> findByAssetId(String assetId);

    List<Asset> findByAssignedToId(Long employeeId);

    List<Asset> findByStatus(String status);

    List<Asset> findByCategory(String category);

    boolean existsByAssetId(String assetId);
}
