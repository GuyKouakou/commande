package com.gestion.commande;

import org.apache.catalina.User;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class CommandeApplication {

	public static void main(String[] args) {
		SpringApplication.run(CommandeApplication.class, args);

		Calculatrice som = new Calculatrice();
		System.out.println(som.addition(5, 10));
		System.out.println(som.addition(5.5, 10.5));
		System.out.println(som.addition(5, 10, 15));
	}


	// Objet utilisateur

	public class User {
		private String nom;
		private String prenoms;

	}


	// Cette est chargée de recuperée un user Base de données
	@Repository
	public interface UserRepository extends JpaRepository<User, String> {
		User findUserByNom(String idUser);
	}

	// Le service qui va appelé le traitement de recuperation d'utilisateur
	@Service
	public class UserService {
		private final UserRepository repo;
		public UserService(UserRepository repo) {
			this.repo = repo;
		}

		// Cette appel le traitement de recuperation
		public User getUser(String idUser){
			User user = new User();
			user = repo.getUser(idUser); // fait l'appel a la base donnée pour recuperer un User
			return user;
		}


	}


}
