package com.dw.latam.web;

import com.dw.latam.domain.DimIndicador;
import com.dw.latam.domain.DimPais;
import com.dw.latam.repository.HechoRepository;
import com.dw.latam.repository.IndicadorRepository;
import com.dw.latam.repository.PaisRepository;
import com.dw.latam.service.ConsultaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Interfaz web: seleccion de Pais + Indicador + Periodo y
 * presentacion de resultados en tabla y grafico.
 */
@Controller
public class ConsultaController {

    private final PaisRepository paisRepo;
    private final IndicadorRepository indicadorRepo;
    private final HechoRepository hechoRepo;
    private final ConsultaService consultaService;

    public ConsultaController(PaisRepository paisRepo,
                              IndicadorRepository indicadorRepo,
                              HechoRepository hechoRepo,
                              ConsultaService consultaService) {
        this.paisRepo = paisRepo;
        this.indicadorRepo = indicadorRepo;
        this.hechoRepo = hechoRepo;
        this.consultaService = consultaService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        cargarSelectores(model, "TODOS", null, 2000, 2024);
        model.addAttribute("totalHechos", hechoRepo.count());
        model.addAttribute("cinta", consultaService.cintaRegional());
        return "index";
    }

    @GetMapping("/consulta")
    public String consulta(@RequestParam(defaultValue = "TODOS") String pais,
                           @RequestParam(required = false) String indicador,
                           @RequestParam(defaultValue = "2000") int desde,
                           @RequestParam(defaultValue = "2024") int hasta,
                           Model model) {

        if (indicador == null || indicador.isBlank()) {
            List<DimIndicador> lista = indicadorRepo.findAllByOrderByCategoriaAscIdIndicadorAsc();
            indicador = lista.isEmpty() ? "NY.GDP.PCAP.CD" : lista.get(0).getCodigo();
        }
        desde = Math.clamp(desde, 2000, 2024);
        hasta = Math.clamp(hasta, desde, 2024);

        ConsultaService.Resultado resultado = consultaService.consultar(pais, indicador, desde, hasta);

        cargarSelectores(model, pais, indicador, desde, hasta);
        model.addAttribute("resultado", resultado);
        model.addAttribute("chartConfig", resultado.configGrafico());
        return "consulta";
    }

    private void cargarSelectores(Model model, String selPais, String selIndicador,
                                  int selDesde, int selHasta) {
        List<DimPais> paises = paisRepo.findAllByOrderByNombreAsc();
        List<DimIndicador> indicadores = indicadorRepo.findAllByOrderByCategoriaAscIdIndicadorAsc();
        List<Integer> anios = new java.util.ArrayList<>();
        for (int a = 2000; a <= 2024; a++) anios.add(a);

        if (selIndicador == null && !indicadores.isEmpty()) {
            selIndicador = indicadores.get(0).getCodigo();
        }

        model.addAttribute("paises", paises);
        model.addAttribute("indicadores", indicadores);
        model.addAttribute("anios", anios);
        model.addAttribute("selPais", selPais == null ? "TODOS" : selPais);
        model.addAttribute("selIndicador", selIndicador);
        model.addAttribute("selDesde", selDesde);
        model.addAttribute("selHasta", selHasta);
    }
}
