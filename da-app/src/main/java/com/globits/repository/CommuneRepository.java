package com.globits.repository;

import com.globits.entity.Commune;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CommuneRepository extends JpaRepository<Commune, Long>{
    List<Commune> findByDistrictId(Long districtId);

    // tìm xã theo mã code
    // dùng trong chức năng import Excel để ánh xạ mã xã từ file Excel sang đối tượng Commune
    Optional<Commune> findByCode(String code);
}
