package repository;

import domain.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    // Método para futuras autenticaciones o búsquedas por credenciales
    Optional<Usuario> findByEmail(String email);
}
