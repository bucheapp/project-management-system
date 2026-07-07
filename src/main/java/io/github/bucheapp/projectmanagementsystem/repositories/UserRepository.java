package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import io.github.bucheapp.projectmanagementsystem.models.Provider;
import io.github.bucheapp.projectmanagementsystem.models.User;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {
	List<User> findByName(String name);
	Optional<User> findByDisplayId(String displayId);
	Optional<User> findByProviderAndProviderId(Provider provider, String providerId);
}
