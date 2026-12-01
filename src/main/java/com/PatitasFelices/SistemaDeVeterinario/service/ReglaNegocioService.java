package com.PatitasFelices.SistemaDeVeterinario.service;

import com.PatitasFelices.SistemaDeVeterinario.Model.Cliente;
import com.PatitasFelices.SistemaDeVeterinario.Model.Mascota;
import com.PatitasFelices.SistemaDeVeterinario.Model.Servicio;
import com.PatitasFelices.SistemaDeVeterinario.repository.CitaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ReglaNegocioService {

    @Autowired private CitaRepository citaRepository;

    public static final int MESES_BENEFICIO_MASCOTA = 5;
    public static final String SERVICIO_BANO = "Baño y Corte de Uñas";


    public boolean tieneDescuentoFidelidad(Cliente c) {
        return c.getCitasCompletadas() >= 5;
    }


    public boolean esVip(Cliente c) {
        return c.getGastoTotal() >= 300;
    }


    public long contarInasistencias(Cliente c) {
        if (c == null || c.getId() == null) return 0;
        return citaRepository.countByClienteIdAndEstado(c.getId(), "No Show");
    }

    public boolean tieneReservaBloqueada(Cliente c) {
        return contarInasistencias(c) >= 2;
    }

    public boolean tieneBanoGratis(Mascota m) {
        return m != null && m.getEdad() > MESES_BENEFICIO_MASCOTA;
    }

    public boolean esBanoGratis(Mascota m, Servicio s) {
        return tieneBanoGratis(m) && SERVICIO_BANO.equalsIgnoreCase(s.getNombre());
    }


    public double calcularMonto(Cliente c, double precio) {
        double monto = precio;
        if (tieneDescuentoFidelidad(c)) monto *= 0.85;                  // RN-01
        return Math.round(monto * 100) / 100.0;
    }


    public double calcularMonto(Cliente c, Mascota m, Servicio s) {
        if (esBanoGratis(m, s)) return 0.0;                             // RN-05
        return calcularMonto(c, s.getPrecio());                         // RN-01
    }

    public List<String> beneficios(Cliente c) {
        List<String> lista = new ArrayList<>();
        if (tieneDescuentoFidelidad(c)) lista.add("15% de descuento por fidelidad");
        if (esVip(c)) lista.add("Cliente VIP: horarios exclusivos");
        return lista;
    }
}
