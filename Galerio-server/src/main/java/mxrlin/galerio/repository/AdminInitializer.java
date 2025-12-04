package mxrlin.galerio.repository;

import jakarta.annotation.PostConstruct;
import mxrlin.galerio.objects.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AdminInitializer {

    private final UserRepository repository;
    private final PasswordEncoder encoder;
    private final Logger logger = LoggerFactory.getLogger(AdminInitializer.class);

    @Value("${galerio.admin.username:admin}")
    private String adminUsername;

    @Value("${galerio.admin.password:admin}")
    private String adminPassword;

    public AdminInitializer(UserRepository repository, PasswordEncoder encoder){
        this.repository = repository;
        this.encoder = encoder;
    }

    @PostConstruct
    public void init(){
        if(repository.count() == 0) {
            User admin = new User(adminUsername, encoder.encode(adminPassword), List.of("USER", "ADMIN"));
            repository.save(admin);
            logger.info("Initialized admin account with username \"" + adminUsername + "\" and the password in the config.");
        }
    }

}
