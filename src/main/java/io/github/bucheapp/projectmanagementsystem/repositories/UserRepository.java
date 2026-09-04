package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.bucheapp.projectmanagementsystem.models.Provider;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.models.UserState;

public interface UserRepository extends JpaRepository<User,Long> {
	Set<User> findByNameAndUserStateAndDeletedAtIsNull(String name,UserState userState);
	Optional<User> findByDisplayIdAndUserStateAndDeletedAtIsNull(String displayId,UserState userState);
	Optional<User> findByDisplayId(String displayId);
	Optional<User> findByProviderAndUserStateAndProviderIdAndDeletedAtIsNull(Provider provider, String providerId,UserState userState);
}
