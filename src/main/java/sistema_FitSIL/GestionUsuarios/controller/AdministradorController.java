package sistema_FitSIL.GestionUsuarios.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import sistema_FitSIL.GestionUsuarios.model.Administrador;
import sistema_FitSIL.GestionUsuarios.model.Usuario;
import sistema_FitSIL.GestionUsuarios.service.AdministradorService;
import sistema_FitSIL.GestionUsuarios.security.JwtService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/administradores")
@CrossOrigin(origins = "http://localhost:3000")
public class AdministradorController {

    @Autowired
    private AdministradorService adminService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    // 🔐 LOGIN ADMINISTRADOR
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {

        String correo = body.get("correo");
        String contrasenia = body.get("contrasenia");

        if (correo == null || contrasenia == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Correo y contraseña son obligatorios"));
        }

        Optional<Administrador> logeado =
                adminService.login(correo, contrasenia);

        if (logeado.isEmpty()) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Credenciales inválidas"));
        }

        Administrador admin = logeado.get();

        // ✅ JWT con rol
        String token = jwtService.generarToken(
                admin.getCorreo(),
                admin.getRol().name()
        );

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("usuario", admin); // compatibilidad frontend
        respuesta.put("token", token);

        return ResponseEntity.ok(respuesta);
    }

    // ➕ REGISTRAR ADMINISTRADOR
    @PostMapping("/registro")
    public ResponseEntity<Administrador> registrar(@RequestBody Administrador admin) {

        admin.setContrasenia(
                passwordEncoder.encode(admin.getContrasenia())
        );

        return ResponseEntity.ok(
                adminService.registrarAdmin(admin)
        );
    }

    // ✏️ ACTUALIZAR PERFIL ADMIN
    @PutMapping("/perfil")
    public ResponseEntity<Administrador> actualizar(
            @RequestParam String email,
            @RequestBody Administrador datos) {

        return ResponseEntity.ok(
                adminService.actualizarAdmin(email, datos)
        );
    }

    // 🗑️ ELIMINAR ADMIN
    @DeleteMapping("/perfil")
    public ResponseEntity<?> eliminar(@RequestParam String email) {

        adminService.eliminarAdmin(email);
        return ResponseEntity.ok(
                Map.of("mensaje", "Administrador eliminado", "email", email)
        );
    }

    // 👥 LISTAR USUARIOS
    @GetMapping("/usuarios")
    public ResponseEntity<List<Usuario>> listarUsuarios() {
        return ResponseEntity.ok(
                adminService.listarUsuarios()
        );
    }

    // 🔄 CAMBIAR ROL DE USUARIO
    @PutMapping("/usuarios/rol")
    public ResponseEntity<Usuario> cambiarRol(
            @RequestParam String email,
            @RequestBody Usuario datos) {

        return ResponseEntity.ok(
                adminService.cambiarRol(
                        email,
                        datos.getRol().name()
                )
        );
    }

    // 📊 ESTADÍSTICAS
    @GetMapping("/usuarios/estadisticas")
    public ResponseEntity<String> estadisticas() {
        return ResponseEntity.ok(
                adminService.estadisticas()
        );
    }

    // 🗑️ ELIMINAR USUARIO
    @DeleteMapping("/usuarios")
    public ResponseEntity<?> eliminarUsuario(@RequestParam String email) {

        adminService.eliminarUsuario(email);
        return ResponseEntity.ok(
                Map.of("mensaje", "Usuario eliminado", "email", email)
        );
    }
}
