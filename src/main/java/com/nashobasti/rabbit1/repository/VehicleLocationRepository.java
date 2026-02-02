package com.nashobasti.rabbit1.repository;

import com.nashobasti.rabbit1.entity.VehicleLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehicleLocationRepository extends JpaRepository<VehicleLocation, Long> {
    
    // Buscar por IMEI
    List<VehicleLocation> findByImei(String imei);
    
    // Buscar por patente
    List<VehicleLocation> findByPatente(String patente);
    
    // Buscar las últimas ubicaciones ordenadas por timestamp
    List<VehicleLocation> findAllByOrderByTimestampDesc();
}
