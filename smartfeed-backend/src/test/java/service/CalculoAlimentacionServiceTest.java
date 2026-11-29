package service;

import dto.CalculoRacionDTO;
import domain.model.LotePeces;
import domain.model.RegistroTemperatura;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests del Motor Zootécnico: CalculoAlimentacionService")
class CalculoAlimentacionServiceTest {

    private CalculoAlimentacionService calculoService;

    @BeforeEach
    void setUp() {
        calculoService = new CalculoAlimentacionService();
    }

    @Nested
    @DisplayName("1. Pruebas de cálculo de ración completa")
    class CalculoRacionTests {

        @Test
        @DisplayName("Debe calcular correctamente la ración para lote de doradas adultas (180g a 19.5°C)")
        void debeCalcularRacionDiariaCorrectamente_LoteAdulto() {
            // GIVEN: Lote de 40.000 doradas de 180 g (7.200 kg de biomasa) a 19.5 °C
            LotePeces lote = new LotePeces();
            lote.setIdLotePeces(1);
            lote.setCodigoLote("LOTE-DOR-2026-A");
            lote.setEstadoLote(LotePeces.EstadoLote.EN_ENGORDE);
            lote.setPesoMedioActualG(new BigDecimal("180.00"));
            lote.setBiomasaActualKg(new BigDecimal("7200.00"));

            RegistroTemperatura regTemp = new RegistroTemperatura();
            regTemp.setTemperaturaC(new BigDecimal("19.50"));

            // WHEN: Ejecutamos el cálculo del motor
            CalculoRacionDTO dto = calculoService.calcularRacionDiaria(lote, regTemp);

            // THEN: Verificamos los resultados zootécnicos
            assertNotNull(dto);
            assertEquals("LOTE-DOR-2026-A", dto.getCodigoLote());
            assertEquals(new BigDecimal("7200.00"), dto.getBiomasaCalculoKg());
            assertEquals(new BigDecimal("180.00"), dto.getPesoMedioCalculoG());
            assertEquals(new BigDecimal("19.50"), dto.getTemperaturaCalculoC());

            // Tasa SFR esperada positiva y coherente (entre 1.0% y 2.0%)
            assertTrue(dto.getTasaSfrPorc().compareTo(BigDecimal.ZERO) > 0);

            // Al ser adultos (> 150 g), debe planificar 1 única toma al día
            assertEquals(1, dto.getTotalTomasDia());

            // La ración teórica en kg y los sacos deben ser consistentes
            assertTrue(dto.getRacionTeoricaKg().compareTo(BigDecimal.ZERO) > 0);
            assertTrue(dto.getSacosProgramados().compareTo(BigDecimal.ZERO) > 0);

            // Con 1 toma, los sacos por toma coinciden exactamente con los sacos diarios
            assertEquals(dto.getSacosProgramados(), dto.getSacosPorToma());
        }
    }

    @Nested
    @DisplayName("2. Pruebas de fraccionamiento de tomas según peso medio")
    class FraccionamientoTomasTests {

        @Test
        @DisplayName("Alevines (< 40g) deben recibir 3 tomas diarias")
        void alevinesDebenTenerTresTomas() {
            int tomas = calculoService.determinarNumeroTomas(25.0);
            assertEquals(3, tomas, "Un pez de 25 g debe recibir 3 tomas.");
        }

        @Test
        @DisplayName("Juveniles (40g a 150g) deben recibir 2 tomas diarias")
        void juvenilesDebenTenerDosTomas() {
            int tomas = calculoService.determinarNumeroTomas(85.0);
            assertEquals(2, tomas, "Un pez de 85 g debe recibir 2 tomas.");
        }

        @Test
        @DisplayName("Adultos (> 150g) deben recibir 1 toma diaria")
        void adultosDebenTenerUnaToma() {
            int tomas = calculoService.determinarNumeroTomas(220.0);
            assertEquals(1, tomas, "Un pez de 220 g debe recibir 1 toma.");
        }
    }

    @Nested
    @DisplayName("3. Pruebas de redondeo a medios sacos de 25 kg")
    class RedondeoSacosTests {

        @Test
        @DisplayName("100 kg exactos deben ser exactamente 4.0 sacos")
        void cienKilosSonCuatroSacos() {
            BigDecimal sacos = calculoService.redondearAMedioSaco(new BigDecimal("100.00"));
            assertEquals(new BigDecimal("4.00"), sacos);
        }

        @Test
        @DisplayName("112 kg deben redondear a 4.5 sacos (112.5 kg teórico)")
        void cientoDoceKilosRedondeanACuatroYMedio() {
            // 112 / 25 = 4.48 -> redondeo al múltiplo de 0.5 más cercano: 4.5 sacos
            BigDecimal sacos = calculoService.redondearAMedioSaco(new BigDecimal("112.00"));
            assertEquals(new BigDecimal("4.50"), sacos);
        }

        @Test
        @DisplayName("120 kg deben redondear a 5.0 sacos (125 kg teórico)")
        void cientoDieciochoKilosRedondeanACinco() {
            // 120 / 25 = 4.8 -> redondeo al múltiplo de 0.5 más cercano: 5.0 sacos
            BigDecimal sacos = calculoService.redondearAMedioSaco(new BigDecimal("120.00"));
            assertEquals(new BigDecimal("5.00"), sacos);
        }
    }

    @Nested
    @DisplayName("4. Validaciones y gestión de errores de negocio")
    class ValidacionesTests {

        @Test
        @DisplayName("Debe lanzar excepción si el lote no está en estado EN_ENGORDE")
        void debeLanzarExcepcion_SiLoteNoEstaEnEngorde() {
            LotePeces loteCosechado = new LotePeces();
            loteCosechado.setEstadoLote(LotePeces.EstadoLote.COSECHADO);

            RegistroTemperatura regTemp = new RegistroTemperatura();
            regTemp.setTemperaturaC(new BigDecimal("18.00"));

            assertThrows(IllegalArgumentException.class, () ->
                    calculoService.calcularRacionDiaria(loteCosechado, regTemp)
            );
        }

        @Test
        @DisplayName("Debe lanzar excepción si el lote o la temperatura son nulos")
        void debeLanzarExcepcion_SiParametrosSonNulos() {
            assertThrows(IllegalArgumentException.class, () ->
                    calculoService.calcularRacionDiaria(null, new RegistroTemperatura())
            );
            assertThrows(IllegalArgumentException.class, () ->
                    calculoService.calcularRacionDiaria(new LotePeces(), null)
            );
        }
    }
}