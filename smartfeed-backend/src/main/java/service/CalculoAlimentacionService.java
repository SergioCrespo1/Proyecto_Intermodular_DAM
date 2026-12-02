package service;

import domain.model.EstadoOrden;
import domain.model.LotePeces;
import domain.model.ProgramacionToma;
import domain.model.RegistroTemperatura;
import dto.CalculoRacionDTO;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import repository.ProgramacionTomaRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CalculoAlimentacionService {

    private static final BigDecimal PESO_SACO_KG = new BigDecimal("25.0");

    private final ProgramacionTomaRepository programacionTomaRepository;

    /**
     * Genera y persiste en base de datos las órdenes de alimentación
     * para un lote de peces en una fecha dada
     */
    @Transactional
    public List<ProgramacionToma> generarOrdenesDiarias(LotePeces lote, RegistroTemperatura registroTemp, LocalDate fechaProgramada) {
        if (fechaProgramada == null) {
            fechaProgramada = LocalDate.now();
        }
        // Control para evitar duplicar faenas en el mismo día
        List<ProgramacionToma> existentes = programacionTomaRepository.findByLotePecesAndFechaProgramada(lote, fechaProgramada);
        if (!existentes.isEmpty()) {
            throw new IllegalStateException("Ya existen órdenes de alimentación programada para el lote"
            + lote.getCodigoLote() + " en la fecha" +  fechaProgramada);
        }

        // Ejecutar el cálculo
        CalculoRacionDTO calculo = calcularRacionDiaria(lote, registroTemp);

        //Crear una entidad ProgramcionToma po cada lance diario
        List<ProgramacionToma> ordenesAGuardar = new ArrayList<>();
        byte totalTomas = calculo.getTotalTomasDia().byteValue();

        for (byte i = 1; i <= totalTomas; i++) {
            ProgramacionToma orden = new ProgramacionToma();
            orden.setLotePeces(lote);
            orden.setFechaProgramada(fechaProgramada);
            orden.setNumeroToma(i);
            orden.setTotalTomasDia(totalTomas);

            orden.setBiomasaCalculoKg(calculo.getBiomasaCalculoKg());
            orden.setPesoMedioCalculoG(calculo.getPesoMedioCalculoG());
            orden.setTemperaturaCalculoC(calculo.getTemperaturaCalculoC());
            orden.setTasaSfrPorc(calculo.getTasaSfrPorc());
            orden.setRacionTeoricaKg(calculo.getRacionTeoricaKg());
            orden.setSacosProgramados(calculo.getSacosPorToma());
            orden.setEstadoOrden(EstadoOrden.PENDIENTE);

            ordenesAGuardar.add(orden);
        }

        //Guardar todas las tomas en una única transacción
        return programacionTomaRepository.saveAll(ordenesAGuardar);

    }

    /**
     * Calcula la ración para un lote de peces dada la temperatura del agua
     */
    public CalculoRacionDTO calcularRacionDiaria(LotePeces lote, RegistroTemperatura registroTemp) {
        if (lote == null || registroTemp == null) {
            throw new IllegalArgumentException("El lote y la temperatura son obligatorios.");

    }
        if (lote.getEstadoLote() != LotePeces.EstadoLote.EN_ENGORDE) {
        throw new IllegalArgumentException("Solo se calculan raciones para lotes activos en estado EN_ENGORDE.");
    }
        BigDecimal pesoMedioG = lote.getPesoMedioActualG();
        BigDecimal biomasaKg = lote.getBiomasaActualKg();
        BigDecimal tempC = registroTemp.getTemperaturaC();

        // Calcular tasa SFR (%) mediante modelo térmico-alométrico
        BigDecimal tasaSfrPorc = calcularTasaSFR(pesoMedioG, tempC);

        // Ración teórica total del día: Biomasa (kg) * (SFR/100)
        BigDecimal racionTeoricaKg = biomasaKg.multiply(tasaSfrPorc).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        // Conversión a sacos de 25Kg
        BigDecimal sacosTotales = redondearAMedioSaco(racionTeoricaKg);

        // Fraccionamiento de tomas según tamaño pez
        int totalTomas = determinarNumeroTomas(pesoMedioG.doubleValue());
        BigDecimal sacosPorToma = sacosTotales.divide(new BigDecimal(totalTomas), 2, RoundingMode.HALF_UP);

        return CalculoRacionDTO.builder()
                .idLotePeces(lote.getIdLotePeces())
                .codigoLote(lote.getCodigoLote())
                .fechaCalculo(LocalDate.now())
                .biomasaCalculoKg(biomasaKg)
                .pesoMedioCalculoG(pesoMedioG)
                .temperaturaCalculoC(tempC)
                .tasaSfrPorc(tasaSfrPorc)
                .racionTeoricaKg(racionTeoricaKg)
                .sacosProgramados(sacosTotales)
                .totalTomasDia(totalTomas)
                .sacosPorToma(sacosPorToma)
                .build();
    }

    /**
     * Ecuación zootécnica de ingesta (Mayer et al.):
     * Rd = 0.017 * W^0.54 * e^(0.09 * T) (g pienso / pez / día)
     * Tasa SFR (%) = (Rd / W) * 100
     */
    public BigDecimal calcularTasaSFR(BigDecimal pesoMedioG, BigDecimal tempC) {
        double w = pesoMedioG.doubleValue();
        double t = tempC.doubleValue();

        double rdIndividualG = 0.017 * Math.pow(w, 0.54) * Math.exp(0.09 * t);
        double sfrPorc = (rdIndividualG / w) * 100.0;

        return BigDecimal.valueOf(sfrPorc).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Regla de negocio de fraccionamiento de lances diarios:
     * - Alevines (< 40 g): 3 tomas
     * - Juveniles (40 g a 150 g): 2 tomas
     * - Adultos (> 150 g): 1 toma
     */
    public int determinarNumeroTomas(double pesoMedioG) {
        if (pesoMedioG < 40.0) {
            return 3;
        } else if (pesoMedioG <= 150.0) {
            return 2;
        } else {
            return 1;
        }
    }

    /**
     * Conversión a sacos: round((kg / 25.0) * 2) / 2
     */
    public BigDecimal redondearAMedioSaco(BigDecimal racionKg) {
        double sacosContinuos = racionKg.divide(PESO_SACO_KG, 4, RoundingMode.HALF_UP).doubleValue();
        double sacosRedondeados = Math.round(sacosContinuos * 2.0) / 2.0;

        return BigDecimal.valueOf(sacosRedondeados).setScale(2, RoundingMode.HALF_UP);
    }
}
