package sistema_FitSIL.GestionUsuarios.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import sistema_FitSIL.GestionUsuarios.model.Administrador;
import sistema_FitSIL.GestionUsuarios.model.Rol;
import sistema_FitSIL.GestionUsuarios.model.Usuario;
import sistema_FitSIL.GestionUsuarios.repository.AdministradorRepository;
import sistema_FitSIL.GestionUsuarios.repository.UsuarioRepository;

import java.util.List;
import java.util.Optional;

@Service
public class AdministradorService {

    @Autowired
    private AdministradorRepository adminRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 🔐 LOGIN ADMIN
    public Optional<Administrador> login(String correo, String contrasenia) {
        return adminRepository.findByCorreo(correo)
                .filter(admin ->
                        passwordEncoder.matches(contrasenia, admin.getContrasenia())
                );
    }

    // ➕ REGISTRAR ADMIN
    public Administrador registrarAdmin(Administrador admin) {
        // ❌ QUITÉ ESTO - Ya viene encriptada del Controller
        // admin.setContrasenia(passwordEncoder.encode(admin.getContrasenia()));
        
        admin.setRol(Rol.ADMINISTRADOR); // Asegurar que sea ADMINISTRADOR
        return adminRepository.save(admin);
    }

    // ✏️ ACTUALIZAR ADMIN
    public Administrador actualizarAdmin(String correo, Administrador datos) {

        Administrador admin = adminRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));

        if (datos.getNombre() != null)
            admin.setNombre(datos.getNombre());

        if (datos.getApellido() != null)
            admin.setApellido(datos.getApellido());

        if (datos.getTelefono() != null)
            admin.setTelefono(datos.getTelefono());

        if (datos.getDepartamento() != null)
            admin.setDepartamento(datos.getDepartamento());

        // ✅ Solo encriptar si se proporciona nueva contraseña
        if (datos.getContrasenia() != null && !datos.getContrasenia().isEmpty()) {
            admin.setContrasenia(
                    passwordEncoder.encode(datos.getContrasenia())
            );
        }

        return adminRepository.save(admin);
    }

    // 🗑️ ELIMINAR ADMIN
    public void eliminarAdmin(String correo) {
        Administrador admin = adminRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));
        adminRepository.delete(admin);
    }

    // 👥 LISTAR USUARIOS
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    // 🔄 CAMBIAR ROL
    public Usuario cambiarRol(String correo, String rol) {

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuario.setRol(Rol.valueOf(rol));
        return usuarioRepository.save(usuario);
    }

    // 🗑️ ELIMINAR USUARIO
    public void eliminarUsuario(String correo) {

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() ->
                        new RuntimeException("Usuario no encontrado: " + correo)
                );

        usuarioRepository.delete(usuario);
    }

    // 📊 ESTADÍSTICAS
    public String estadisticas() {

        long totalUsuarios = usuarioRepository.count();

        long admins = usuarioRepository.findAll().stream()
                .filter(u -> u.getRol() == Rol.ADMINISTRADOR)
                .count();

        long usuarios = totalUsuarios - admins;

        return String.format(
                "{\"total\":%d,\"administradores\":%d,\"usuarios\":%d}",
                totalUsuarios,
                admins,
                usuarios
        );
    }
}