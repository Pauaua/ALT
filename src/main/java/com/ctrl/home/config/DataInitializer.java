package com.ctrl.home.config;

import com.ctrl.home.models.Cargo;
import com.ctrl.home.models.Usuario;
import com.ctrl.home.repositories.CargoRepository;
import com.ctrl.home.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CargoRepository cargoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== INICIALIZANDO DATOS ===");

        // 1. Crear cargo base si no existe
        Cargo cargoAdmin = null;
        Cargo cargoMiembro = null;

        if (cargoRepository.findByNombre("Coordinador General").isEmpty()) {
            Cargo c = new Cargo();
            c.setNombre("Coordinador General");
            c.setDescripcion("Coordina y supervisa todas las actividades de la organización");
            c.setTareasPrincipales("Planificación estratégica, gestión de proyectos, coordinación de equipos");
            c.setTareasSecundarias("Informes de avance, comunicación externa");
            cargoAdmin = cargoRepository.save(c);
            System.out.println("Cargo 'Coordinador General' creado");
        } else {
            cargoAdmin = cargoRepository.findByNombre("Coordinador General").get();
        }

        if (cargoRepository.findByNombre("Miembro de Campo").isEmpty()) {
            Cargo c = new Cargo();
            c.setNombre("Miembro de Campo");
            c.setDescripcion("Ejecuta actividades operativas en terreno");
            c.setTareasPrincipales("Siembra, mantenimiento, registro de datos");
            c.setTareasSecundarias("Apoyo logístico, capacitaciones");
            cargoMiembro = cargoRepository.save(c);
            System.out.println("Cargo 'Miembro de Campo' creado");
        } else {
            cargoMiembro = cargoRepository.findByNombre("Miembro de Campo").get();
        }

        // 2. Crear usuario ADMIN
        if (usuarioRepository.findByEmail("admin@ctrl.com").isEmpty()) {
            Usuario admin = new Usuario();
            admin.setUsername("admin");
            admin.setNombre("Administrador");
            admin.setApellido("Principal");
            admin.setEmail("admin@ctrl.com");
            admin.setPassword(passwordEncoder.encode("Admin123"));
            admin.setRol("ADMIN");
            admin.setEstado("ACTIVO");
            admin.setTelefono("+56 9 0000 0000");
            admin.setCargo(cargoAdmin);
            usuarioRepository.save(admin);
            System.out.println("Usuario ADMIN creado: admin@ctrl.com / Admin123");
        } else {
            System.out.println("Usuario ADMIN ya existe");
        }

        // 3. Crear usuario MEMBER
        if (usuarioRepository.findByEmail("miembro@ctrl.com").isEmpty()) {
            Usuario member = new Usuario();
            member.setUsername("miembro");
            member.setNombre("Miembro");
            member.setApellido("De Prueba");
            member.setEmail("miembro@ctrl.com");
            member.setPassword(passwordEncoder.encode("Member123"));
            member.setRol("MEMBER");
            member.setEstado("ACTIVO");
            member.setTelefono("+56 9 1111 1111");
            if (cargoMiembro != null) member.setCargo(cargoMiembro);
            usuarioRepository.save(member);
            System.out.println("Usuario MEMBER creado: miembro@ctrl.com / Member123");
        } else {
            System.out.println("Usuario MEMBER ya existe");
        }

        System.out.println("Total usuarios: " + usuarioRepository.count());
        System.out.println("=== FIN INICIALIZACIÓN ===");
    }
}
