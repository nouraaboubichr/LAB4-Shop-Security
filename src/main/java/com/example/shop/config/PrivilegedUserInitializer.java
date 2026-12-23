package com.example.shop.config;

import com.example.shop.entity.User;
import com.example.shop.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;

@Component
public class PrivilegedUserInitializer implements CommandLineRunner {
    private final UserRepository repo; private final PasswordEncoder encoder;
    @Value("${app.admin.username:admin}") private String adminName;
    @Value("${app.admin.email:admin@shop.local}") private String adminEmail;
    @Value("${app.admin.password:}") private String adminPassword;
    @Value("${app.manager.username:manager}") private String managerName;
    @Value("${app.manager.email:manager@shop.local}") private String managerEmail;
    @Value("${app.manager.password:}") private String managerPassword;
    public PrivilegedUserInitializer(UserRepository repo,PasswordEncoder encoder){this.repo=repo;this.encoder=encoder;}
    @Override public void run(String... args){
        create(adminName,adminEmail,adminPassword,"ADMIN");
        create(managerName,managerEmail,managerPassword,"MANAGER");
    }
    private void create(String name,String email,String password,String role){
        if(password.isBlank())return; // Pas de compte privilégié par défaut.
        if(password.length()<8||password.getBytes(StandardCharsets.UTF_8).length>72)
            throw new IllegalArgumentException("Mot de passe initial invalide pour "+role);
        var existing=repo.findByUsername(name);
        if(existing.isPresent()){
            if(!role.equals(existing.get().getRole())) throw new IllegalStateException("Le nom initial existe avec un autre rôle");
            return; // Ne jamais remplacer un compte ou son mot de passe.
        }
        if(repo.existsByEmail(email))throw new IllegalStateException("L'email initial existe déjà");
        repo.save(new User(name,email,encoder.encode(password),role));
    }
}
