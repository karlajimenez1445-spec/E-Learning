package jjm_elearning.controller;

import java.security.Principal;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.WebDataBinder;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;

import jjm_elearning.dto.RegistroInstructorDTO;

import jjm_elearning.service.AdminService;
import jjm_elearning.service.AdminService.ResumenPanel;
import jjm_elearning.service.AdminService.ResumenInstructores;
import jjm_elearning.service.AdminService.InstructorDetalle;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {

        this.adminService = adminService;
    }

    // ==============================================
    // PROTEGER CAMPOS DEL REGISTRO DE INSTRUCTORES
    // ==============================================

    @InitBinder("registroInstructor")
    public void configurarRegistroInstructor(
            WebDataBinder binder) {

        binder.setAllowedFields(
                "nombreCompleto",
                "correo",
                "password",
                "confirmarPassword"
        );
    }

    // ==============================================
    // 1. PANEL PRINCIPAL DEL ADMINISTRADOR
    // ==============================================

    @GetMapping("/panel")
    public String panelAdministrador(
            Principal principal,
            Model model) {

        if (principal == null) {

            return "redirect:/login";
        }

        String correo = principal.getName();

        ResumenPanel resumen =
                adminService.obtenerResumenPanel(correo);

        // INFORMACION DEL ADMINISTRADOR

        model.addAttribute(
                "nombreCompleto",
                resumen.nombreCompleto()
        );

        model.addAttribute(
                "correo",
                resumen.correo()
        );

        // ESTADISTICAS DE USUARIOS

        model.addAttribute(
                "totalUsuarios",
                resumen.totalUsuarios()
        );

        model.addAttribute(
                "totalEstudiantes",
                resumen.totalEstudiantes()
        );

        model.addAttribute(
                "totalInstructores",
                resumen.totalInstructores()
        );

        model.addAttribute(
                "totalAdministradores",
                resumen.totalAdministradores()
        );

        model.addAttribute(
                "usuariosActivos",
                resumen.usuariosActivos()
        );

        model.addAttribute(
                "usuariosInactivos",
                resumen.usuariosInactivos()
        );

        // ESTADISTICAS DE CURSOS

        model.addAttribute(
                "totalCursos",
                resumen.totalCursos()
        );

        model.addAttribute(
                "cursosActivos",
                resumen.cursosActivos()
        );

        model.addAttribute(
                "totalModulos",
                resumen.totalModulos()
        );

        model.addAttribute(
                "totalLecciones",
                resumen.totalLecciones()
        );

        model.addAttribute(
                "totalAsignaciones",
                resumen.totalAsignaciones()
        );

        // CONFIGURACION DE LA PAGINA

        model.addAttribute(
                "paginaActiva",
                "inicio"
        );

        model.addAttribute(
                "tituloPagina",
                "Panel administrativo"
        );

        return "admin/panel";
    }

    // ==============================================
    // 2. CONSULTAR USUARIOS
    // ==============================================

    @GetMapping("/usuarios")
    public String consultarUsuarios(
            Principal principal,
            Model model) {

        if (principal == null) {

            return "redirect:/login";
        }

        String correo = principal.getName();

        cargarDatosAdministrador(correo, model);

        model.addAttribute(
                "usuarios",
                adminService.obtenerUsuarios(correo)
        );

        model.addAttribute(
                "paginaActiva",
                "usuarios"
        );

        model.addAttribute(
                "tituloPagina",
                "Administracion de usuarios"
        );

        return "admin/usuarios";
    }

    // ==============================================
    // 3. CONSULTAR INSTRUCTORES
    // ==============================================

    @GetMapping("/instructores")
    public String consultarInstructores(
            Principal principal,
            Model model) {

        if (principal == null) {

            return "redirect:/login";
        }

        String correo = principal.getName();

        cargarDatosModuloInstructores(
                correo,
                model
        );

        return "admin/instructores";
    }

    // ==============================================
    // 4. REGISTRAR NUEVO INSTRUCTOR
    // ==============================================

    @PostMapping("/instructores/registrar")
    public String registrarInstructor(

            @Valid
            @ModelAttribute("registroInstructor")
            RegistroInstructorDTO registroInstructor,

            BindingResult bindingResult,

            Principal principal,

            RedirectAttributes redirectAttributes) {

        if (principal == null) {

            return "redirect:/login";
        }

        String correo = principal.getName();

        adminService.obtenerAdministrador(correo);

        // VALIDAR INFORMACION DEL FORMULARIO

        if (bindingResult.hasErrors()) {

            String mensaje = bindingResult
                    .getAllErrors()
                    .stream()
                    .map(error -> error.getDefaultMessage())
                    .filter(java.util.Objects::nonNull)
                    .findFirst()
                    .orElse(
                            "Verifica la informacion del formulario."
                    );

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    mensaje
            );

            conservarDatosRegistro(
                    registroInstructor,
                    redirectAttributes
            );

            return "redirect:/admin/instructores";
        }

        try {

            adminService.registrarInstructor(
                    correo,
                    registroInstructor
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El instructor fue registrado correctamente."
            );

        } catch (ResponseStatusException e) {

            manejarErrorOperacion(
                    e,
                    redirectAttributes,
                    "No fue posible registrar al instructor."
            );

            conservarDatosRegistro(
                    registroInstructor,
                    redirectAttributes
            );

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "No fue posible registrar al instructor. "
                    + "Verifica que el correo no este registrado."
            );

            conservarDatosRegistro(
                    registroInstructor,
                    redirectAttributes
            );
        }

        return "redirect:/admin/instructores";
    }

    // ==============================================
    // 5. CONSULTAR DETALLE DE UN INSTRUCTOR
    // ==============================================

    @GetMapping("/instructores/{idInstructor}")
    public String consultarDetalleInstructor(

            @PathVariable("idInstructor")
            Long idInstructor,

            Principal principal,

            Model model,

            RedirectAttributes redirectAttributes) {

        if (principal == null) {

            return "redirect:/login";
        }

        String correo = principal.getName();

        cargarDatosAdministrador(
                correo,
                model
        );

        try {

            InstructorDetalle instructor =
                    adminService.obtenerDetalleInstructor(
                            correo,
                            idInstructor
                    );

            model.addAttribute(
                    "instructor",
                    instructor
            );

            model.addAttribute(
                    "cursos",
                    instructor.cursos()
            );

            model.addAttribute(
                    "totalCursos",
                    instructor.totalCursos()
            );

            model.addAttribute(
                    "totalModulos",
                    instructor.totalModulos()
            );

            model.addAttribute(
                    "totalLecciones",
                    instructor.totalLecciones()
            );

            model.addAttribute(
                    "totalVideos",
                    instructor.totalVideos()
            );

            model.addAttribute(
                    "totalDocumentos",
                    instructor.totalDocumentos()
            );

            model.addAttribute(
                    "paginaActiva",
                    "instructores"
            );

            model.addAttribute(
                    "tituloPagina",
                    "Detalle del instructor"
            );

            return "admin/detalle-instructor";

        } catch (ResponseStatusException e) {

            manejarErrorOperacion(
                    e,
                    redirectAttributes,
                    "No fue posible consultar al instructor."
            );

            return "redirect:/admin/instructores";
        }
    }

    // ==============================================
    // 6. ACTIVAR INSTRUCTOR
    // ==============================================

    @PostMapping("/instructores/{idInstructor}/activar")
    public String activarInstructor(

            @PathVariable("idInstructor")
            Long idInstructor,

            Principal principal,

            RedirectAttributes redirectAttributes) {

        if (principal == null) {

            return "redirect:/login";
        }

        return actualizarEstadoInstructor(
                principal.getName(),
                idInstructor,
                true,
                redirectAttributes
        );
    }

    // ==============================================
    // 7. DESACTIVAR INSTRUCTOR
    // ==============================================

    @PostMapping("/instructores/{idInstructor}/desactivar")
    public String desactivarInstructor(

            @PathVariable("idInstructor")
            Long idInstructor,

            Principal principal,

            RedirectAttributes redirectAttributes) {

        if (principal == null) {

            return "redirect:/login";
        }

        return actualizarEstadoInstructor(
                principal.getName(),
                idInstructor,
                false,
                redirectAttributes
        );
    }

    // ==============================================
    // 8. CONSULTAR CURSOS ACTIVOS
    // ==============================================

    @GetMapping("/cursos")
    public String consultarCursos(
            Principal principal,
            Model model) {

        if (principal == null) {

            return "redirect:/login";
        }

        String correo = principal.getName();

        cargarDatosAdministrador(correo, model);

        model.addAttribute(
                "cursos",
                adminService.obtenerCursosActivos(correo)
        );

        model.addAttribute(
                "paginaActiva",
                "cursos"
        );

        model.addAttribute(
                "tituloPagina",
                "Administracion de cursos"
        );

        return "admin/cursos";
    }

    // ==============================================
    // 9. MODULO DE ASIGNACION DE CURSOS
    // ==============================================

    @GetMapping("/asignaciones")
    public String consultarAsignaciones(
            Principal principal,
            Model model) {

        if (principal == null) {

            return "redirect:/login";
        }

        String correo = principal.getName();

        cargarDatosAdministrador(correo, model);

        // INSTRUCTORES DISPONIBLES

        model.addAttribute(
                "instructores",
                adminService.obtenerInstructores(correo)
        );

        // CURSOS DISPONIBLES

        model.addAttribute(
                "cursos",
                adminService.obtenerCursosActivos(correo)
        );

        // ASIGNACIONES REGISTRADAS

        model.addAttribute(
                "asignaciones",
                adminService.obtenerAsignaciones(correo)
        );

        // CONFIGURACION DE LA PAGINA

        model.addAttribute(
                "paginaActiva",
                "asignaciones"
        );

        model.addAttribute(
                "tituloPagina",
                "Asignacion de cursos"
        );

        return "admin/asignaciones";
    }

    // ==============================================
    // 10. ASIGNAR CURSO A UN INSTRUCTOR
    // ==============================================

    @PostMapping("/asignaciones/crear")
    public String asignarCurso(

            @RequestParam("idCurso")
            Long idCurso,

            @RequestParam("idInstructor")
            Long idInstructor,

            Principal principal,

            RedirectAttributes redirectAttributes) {

        if (principal == null) {

            return "redirect:/login";
        }

        String correo = principal.getName();

        adminService.obtenerAdministrador(correo);

        try {

            adminService.asignarCurso(
                    correo,
                    idCurso,
                    idInstructor
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El curso fue asignado correctamente."
            );

        } catch (ResponseStatusException e) {

            manejarErrorOperacion(
                    e,
                    redirectAttributes,
                    "No fue posible realizar la asignacion."
            );

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "No fue posible guardar la asignacion. "
                    + "Verifica que no exista previamente."
            );
        }

        return "redirect:/admin/asignaciones";
    }

    // ==============================================
    // 11. RETIRAR ASIGNACION DE UN CURSO
    // ==============================================

    @PostMapping("/asignaciones/retirar")
    public String retirarAsignacion(

            @RequestParam("idCurso")
            Long idCurso,

            @RequestParam("idInstructor")
            Long idInstructor,

            Principal principal,

            RedirectAttributes redirectAttributes) {

        if (principal == null) {

            return "redirect:/login";
        }

        String correo = principal.getName();

        adminService.obtenerAdministrador(correo);

        try {

            adminService.retirarAsignacion(
                    correo,
                    idCurso,
                    idInstructor
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La asignacion fue retirada correctamente."
            );

        } catch (ResponseStatusException e) {

            manejarErrorOperacion(
                    e,
                    redirectAttributes,
                    "No fue posible retirar la asignacion."
            );

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "No fue posible retirar la asignacion."
            );
        }

        return "redirect:/admin/asignaciones";
    }

    // ==============================================
    // 12. CARGAR DATOS DEL ADMINISTRADOR
    // ==============================================

    private void cargarDatosAdministrador(
            String correo,
            Model model) {

        var administrador =
                adminService.obtenerAdministrador(correo);

        model.addAttribute(
                "nombreCompleto",
                administrador.getNombreCompleto()
        );

        model.addAttribute(
                "correo",
                administrador.getCorreo()
        );
    }

    // ==============================================
    // 13. CARGAR DATOS DEL MODULO DE INSTRUCTORES
    // ==============================================

    private void cargarDatosModuloInstructores(
            String correo,
            Model model) {

        cargarDatosAdministrador(
                correo,
                model
        );

        ResumenInstructores resumen =
                adminService.obtenerResumenInstructores(
                        correo
                );

        // LISTADO DE INSTRUCTORES

        model.addAttribute(
                "instructores",
                resumen.instructores()
        );

        // ESTADISTICAS DE INSTRUCTORES

        model.addAttribute(
                "totalInstructores",
                resumen.totalInstructores()
        );

        model.addAttribute(
                "instructoresActivos",
                resumen.instructoresActivos()
        );

        model.addAttribute(
                "instructoresInactivos",
                resumen.instructoresInactivos()
        );

        // ESTADISTICAS DE CURSOS

        model.addAttribute(
                "totalAsignaciones",
                resumen.totalAsignaciones()
        );

        model.addAttribute(
                "totalCursosAsignados",
                resumen.totalCursosAsignados()
        );

        model.addAttribute(
                "totalModulos",
                resumen.totalModulos()
        );

        model.addAttribute(
                "totalLecciones",
                resumen.totalLecciones()
        );

        model.addAttribute(
                "totalVideos",
                resumen.totalVideos()
        );

        model.addAttribute(
                "totalDocumentos",
                resumen.totalDocumentos()
        );

        // FORMULARIO DE REGISTRO

        if (!model.containsAttribute("registroInstructor")) {

            model.addAttribute(
                    "registroInstructor",
                    new RegistroInstructorDTO()
            );
        }

        if (!model.containsAttribute("abrirFormulario")) {

            model.addAttribute(
                    "abrirFormulario",
                    false
            );
        }

        // CONFIGURACION DE LA PAGINA

        model.addAttribute(
                "paginaActiva",
                "instructores"
        );

        model.addAttribute(
                "tituloPagina",
                "Administracion de instructores"
        );
    }

    // ==============================================
    // 14. ACTUALIZAR ESTADO DEL INSTRUCTOR
    // ==============================================

    private String actualizarEstadoInstructor(

            String correo,

            Long idInstructor,

            boolean activo,

            RedirectAttributes redirectAttributes) {

        adminService.obtenerAdministrador(correo);

        try {

            adminService.cambiarEstadoInstructor(
                    correo,
                    idInstructor,
                    activo
            );

            String mensaje = activo
                    ? "El instructor fue activado correctamente."
                    : "El instructor fue desactivado correctamente.";

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    mensaje
            );

        } catch (ResponseStatusException e) {

            manejarErrorOperacion(
                    e,
                    redirectAttributes,
                    "No fue posible actualizar al instructor."
            );

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "No fue posible actualizar el estado."
            );
        }

        return "redirect:/admin/instructores";
    }

    // ==============================================
    // 15. CONSERVAR DATOS DEL FORMULARIO
    // SIN CONSERVAR CONTRASENAS
    // ==============================================

    private void conservarDatosRegistro(

            RegistroInstructorDTO registro,

            RedirectAttributes redirectAttributes) {

        RegistroInstructorDTO datosSeguros =
                new RegistroInstructorDTO();

        String nombre = registro.getNombreCompleto();

        String correo = registro.getCorreo();

        if (nombre != null && nombre.length() <= 150) {

            datosSeguros.setNombreCompleto(nombre);
        }

        if (correo != null && correo.length() <= 150) {

            datosSeguros.setCorreo(correo);
        }

        redirectAttributes.addFlashAttribute(
                "registroInstructor",
                datosSeguros
        );

        redirectAttributes.addFlashAttribute(
                "abrirFormulario",
                true
        );
    }

    // ==============================================
    // 16. MANEJAR ERRORES DE OPERACIONES
    // ==============================================

    private void manejarErrorOperacion(

            ResponseStatusException e,

            RedirectAttributes redirectAttributes,

            String mensajePredeterminado) {

        int estado = e.getStatusCode().value();

        // NO OCULTAR ERRORES DE SEGURIDAD
        // NI ERRORES INTERNOS DEL SERVIDOR

        if (estado != 400
                && estado != 404
                && estado != 409) {

            throw e;
        }

        redirectAttributes.addFlashAttribute(
                "mensajeError",
                e.getReason() != null
                        ? e.getReason()
                        : mensajePredeterminado
        );
    }

}