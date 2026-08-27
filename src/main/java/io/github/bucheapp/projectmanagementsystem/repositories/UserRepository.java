package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.bucheapp.projectmanagementsystem.models.Provider;
import io.github.bucheapp.projectmanagementsystem.models.User;

public interface UserRepository extends JpaRepository<User,Long> {
	List<User> findByName(String name);
	Optional<User> findByDisplayId(String displayId);
	Optional<User> findByProviderAndProviderId(Provider provider, String providerId);
}
