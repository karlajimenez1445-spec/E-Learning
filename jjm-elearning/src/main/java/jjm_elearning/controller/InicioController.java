package jjm_elearning.controller;

import jjm_elearning.model.Curso;
import jjm_elearning.service.CursoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
public class InicioController {

    private final CursoService cursoService;

    public InicioController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @GetMapping("/")
    public String inicio(Model model) {

        List<Curso> cursos =
                cursoService.listarCursosActivos();

        model.addAttribute("cursos", cursos);
        model.addAttribute("totalCursos", cursos.size());

        return "index";
    }

    @GetMapping("/api/cursos")
    @ResponseBody
    public List<Curso> obtenerCursos() {

        return cursoService.listarCursosActivos();
    }
}