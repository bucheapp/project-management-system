package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.bucheapp.projectmanagementsystem.models.Provider;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.models.UserState;

public interface UserRepository extends JpaRepository<User,Long> {
	Set<User> findByNameAndStateAndDeletedAtIsNull(String name,UserState state);
	Optional<User> findByProviderAndProviderId(Provider provider, String providerId);
	Optional<User> findByDisplayIdAndStateAndDeletedAtIsNull(String displayId,UserState state);
	Optional<User> findByDisplayId(String displayId);
	Optional<User> findByDisplayName(String displayName);
	Optional<User> findByEmail(String email);
	Optional<User> findByProviderAndProviderIdAndStateAndDeletedAtIsNull(Provider provider, String providerId,UserState state);
}
