package com.nashobasti.rabbit1.service;

import com.nashobasti.rabbit1.entity.VehicleLocation;
import com.nashobasti.rabbit1.repository.VehicleLocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class VehicleLocationService {
    
    @Autowired
    private VehicleLocationRepository repository;
    
    public void processLocationMessage(String message) {
        try {
            VehicleLocation location = parseMessage(message);
            if (location != null) {
                VehicleLocation saved = repository.save(location);
                System.out.println(" [✓] Ubicación guardada en BD - ID: " + saved.getId() + 
                                 " | IMEI: " + saved.getImei() + 
                                 " | Patente: " + saved.getPatente() +
                                 " | Lat: " + saved.getLatitud() + 
                                 " | Lng: " + saved.getLongitud());
            }
        } catch (Exception e) {
            System.err.println(" [✗] Error procesando mensaje: " + e.getMessage());
            System.err.println(" [✗] Mensaje: " + message);
        }
    }
    
    private VehicleLocation parseMessage(String message) {
        // Patrón para: "vehiculo imei XXXXXX patente XXXXX latitud x.x longitud x.x"
        String pattern = "vehiculo\\s+imei\\s+(\\S+)\\s+patente\\s+(\\S+)\\s+latitud\\s+([\\d.-]+)\\s+longitud\\s+([\\d.-]+)";
        Pattern regex = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE);
        Matcher matcher = regex.matcher(message);
        
        if (matcher.find()) {
            try {
                String imei = matcher.group(1);
                String patente = matcher.group(2);
                Double latitud = Double.parseDouble(matcher.group(3));
                Double longitud = Double.parseDouble(matcher.group(4));
                
                // Validar que todos los datos estén presentes
                if (imei == null || imei.trim().isEmpty()) {
                    throw new IllegalArgumentException("IMEI no puede estar vacío");
                }
                if (patente == null || patente.trim().isEmpty()) {
                    throw new IllegalArgumentException("Patente no puede estar vacía");
                }
                if (latitud < -90 || latitud > 90) {
                    throw new IllegalArgumentException("Latitud fuera de rango válido (-90 a 90)");
                }
                if (longitud < -180 || longitud > 180) {
                    throw new IllegalArgumentException("Longitud fuera de rango válido (-180 a 180)");
                }
                
                return new VehicleLocation(imei, patente, latitud, longitud);
                
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Error en formato de coordenadas: " + e.getMessage());
            }
        } else {
            throw new IllegalArgumentException("Formato de mensaje inválido. Esperado: 'vehiculo imei XXXXXX patente XXXXX latitud x.x longitud x.x'");
        }
    }
}
