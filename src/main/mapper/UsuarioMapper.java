

import com.appLogin.appLogin.model.User;
import com.appLogin.appLogin.model.UsuarioDTO;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {
    
    User toEntity(UsuarioDTO dto);
    UsuarioDTO toDTO(User entity);
}
