package org.elizsir.infrastructure.postgres.adapters;

import lombok.RequiredArgsConstructor;
import org.elizsir.domain.entities.User;
import org.elizsir.domain.repositories.UserRepository;
import org.elizsir.infrastructure.postgres.mappers.UserJPAMapper;
import org.elizsir.infrastructure.postgres.repositories.UserJPARepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Repository
public class UserRepositoryAdapter implements UserRepository {
    private final UserJPARepository userJPARepository;
    private final UserJPAMapper userJPAMapper;

    @Override
    public User save(User user) {
        var userJPA = userJPARepository.save(userJPAMapper.toJPA(user));
        return userJPAMapper.toModel(userJPA);
    }

    @Override
    public Optional<User> findById(UUID id) {
        var userJPAOptions = userJPARepository.findById(id);

        return userJPAOptions.map(userJPAMapper::toModel);
    }

    @Override
    public Optional<User> findByName(String name) {
        var userJPAOptions = userJPARepository.findByName(name);

        return userJPAOptions.map(userJPAMapper::toModel);
    }

    @Override
    public List<User> findAll() {
        var usersJPA = userJPARepository.findAll();

        return usersJPA.stream().map(userJPAMapper::toModel).toList();
    }
}
