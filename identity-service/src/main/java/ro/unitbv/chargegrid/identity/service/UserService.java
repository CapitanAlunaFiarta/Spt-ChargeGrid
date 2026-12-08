package ro.unitbv.chargegrid.identity.service;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unitbv.chargegrid.common.ApiException;
import ro.unitbv.chargegrid.common.PageResponse;
import ro.unitbv.chargegrid.identity.dto.AuthDtos.UserDto;
import ro.unitbv.chargegrid.identity.dto.AuthDtos.UserUpdateRequest;
import ro.unitbv.chargegrid.identity.entity.User;
import ro.unitbv.chargegrid.identity.repository.RoleRepository;
import ro.unitbv.chargegrid.identity.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository users;
    private final RoleRepository roles;

    public UserService(UserRepository users, RoleRepository roles) {
        this.users = users;
        this.roles = roles;
    }

    @Transactional(readOnly = true)
    public UserDto get(long id) {
        return UserDto.from(find(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<UserDto> list(Pageable pageable) {
        return PageResponse.of(users.findAll(pageable).map(UserDto::from));
    }

    /** Rolul primit îl înlocuiește pe cel vechi (fiecare cont are un singur rol activ). */
    @Transactional
    public UserDto update(long id, UserUpdateRequest req) {
        User user = find(id);
        if (req.role() != null) {
            user.getRoles().clear();
            user.getRoles().add(roles.findByName(req.role()).orElseThrow());
        }
        if (req.enabled() != null) {
            user.setEnabled(req.enabled());
        }
        return UserDto.from(user);
    }

    @Transactional
    public void delete(long id) {
        users.delete(find(id));
    }

    private User find(long id) {
        return users.findById(id).orElseThrow(() -> ApiException.notFound("Utilizatorul " + id));
    }
}
