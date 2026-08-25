package com.dw.latam.etl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Orquestador del proceso ETL completo.
 * Se activa unicamente con la propiedad etl.enabled=true:
 *
 *   mvn spring-boot:run -Dspring-boot.run.arguments="--etl.enabled=true"
 *   java -jar dw-latam-1.0.0.jar --etl.enabled=true
 */
@Component
public class EtlJob implements ApplicationRunner {

    private final WorldBankClient cliente;
    private final TransformService transformador;
    private final CsvExporter exportadorCsv;
    private final LoadService cargador;

    @Value("${etl.enabled:false}")
    private boolean habilitado;

    @Value("${etl.base-dir:../data}")
    private String dirBase;

    @Value("${etl.anio-desde:2000}")
    private int anioDesde;

    @Value("${etl.anio-hasta:2024}")
    private int anioHasta;

    public EtlJob(WorldBankClient cliente,
                  TransformService transformador,
                  CsvExporter exportadorCsv,
                  LoadService cargador) {
        this.cliente = cliente;
        this.transformador = transformador;
        this.exportadorCsv = exportadorCsv;
        this.cargador = cargador;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!habilitado) {
            return; // arranque normal en modo web
        }
        System.out.println("==========================================================");
        System.out.println("  PROCESO ETL - Data Warehouse America Latina (2000-2024)");
        System.out.println("==========================================================");

        Path base = Paths.get(dirBase).toAbsolutePath().normalize();
        Path dirRaw = base.resolve("raw");
        Path dirProcesados = base.resolve("processed");

        // ---------- EXTRACT ----------
        String paises = String.join(";", TransformService.PAISES.keySet());
        Map<String, List<RawRecord>> crudos = new LinkedHashMap<>();
        for (String indicador : TransformService.INDICADORES.keySet()) {
            crudos.put(indicador, cliente.extraer(paises, indicador, anioDesde, anioHasta, dirRaw));
        }

        // ---------- TRANSFORM ----------
        ResultadoTransformacion resultado = transformador.transformar(crudos, anioDesde, anioHasta);
        exportadorCsv.exportar(resultado, dirProcesados);

        // ---------- LOAD ----------
        cargador.cargar(resultado);

        System.out.println("----------------------------------------------------------");
        System.out.println("ETL FINALIZADO CORRECTAMENTE");
        System.out.println("  JSON crudos      : " + dirRaw);
        System.out.println("  CSV procesados   : " + dirProcesados);
        System.out.println("  Hechos cargados  : " + resultado.hechos.size());
        System.out.println("==========================================================");
    }

    /** Orden estable de indicadores para lecturas reproducibles. */
    static List<String> codigosIndicadores() {
        return new ArrayList<>(TransformService.INDICADORES.keySet());
    }
}
