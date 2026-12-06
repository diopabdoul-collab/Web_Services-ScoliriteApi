package sn.edu.ept.milia.ScolariteApi;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import sn.edu.ept.milia.ScolariteApi.services.EtudiantService;
import sn.edu.ept.milia.ScolariteApi.controller.EtudiantController;
import sn.edu.ept.milia.ScolariteApi.entities.Etudiant;
import sn.edu.ept.milia.ScolariteApi.entities.Genre;
import sn.edu.ept.milia.ScolariteApi.init.DataGenUtils;
import sn.edu.ept.milia.ScolariteApi.repositories.EtudiantRepository;

import java.time.LocalDate;
import java.time.Period;
import java.util.Arrays;

@SpringBootTest
@ActiveProfiles("test")
class ScolariteApiApplicationTests {

	@Autowired
	private EtudiantService etudiantService;

	@Autowired
	private EtudiantRepository etudiantRepository;

	@Autowired
	private EtudiantController etudiantController;

	@Value("${tests.nbEtudiants}")
	private Integer nbEtudiantsAttendus;

	@Test
	void contextLoads() {
	}

	@Test
	void generatesAnIdWhenAnEtudiantIsSaved() {
		Etudiant etudiant = new Etudiant();

		Etudiant savedEtudiant = etudiantRepository.saveAndFlush(etudiant);

		Assertions.assertNotNull(savedEtudiant.getId());
	}

	@Test
	void findsAnEtudiantById() {
		Etudiant savedEtudiant = etudiantRepository.saveAndFlush(new Etudiant());

		var result = etudiantService.findById(savedEtudiant.getId());

		Assertions.assertTrue(result.isPresent());
		Assertions.assertEquals(savedEtudiant.getId(), result.orElseThrow().getId());
	}

	@Test
	void initializesStudentsFromDataGenUtils() {
		var students = etudiantRepository.findAll().stream()
				.filter(etudiant -> etudiant.getDateModification() != null)
				.toList();

//		Assertions.assertEquals(100, students.size());
		Assertions.assertEquals(nbEtudiantsAttendus, students.size());
		LocalDate aujourdhui = LocalDate.now();
		for (Etudiant etudiant : students) {
			Assertions.assertNotNull(etudiant.getAdresse());
			Assertions.assertNotNull(etudiant.getTelephone());
			Assertions.assertNotNull(etudiant.getGenre());
			Assertions.assertNotNull(etudiant.getDateNaissance());
			Assertions.assertNotNull(etudiant.getIsSenegalais());
			Assertions.assertNotNull(etudiant.getEmail());
			Assertions.assertTrue(etudiant.getEmail().contains("@ept.edu.sn"));
			Assertions.assertNotNull(etudiant.getMotDePasse());
			Assertions.assertEquals(5, etudiant.getMotDePasse().length());

			int age = Period.between(etudiant.getDateNaissance(), aujourdhui).getYears();
			Assertions.assertTrue(age >= 22 && age <= 35,
					"L'âge généré doit être compris entre 22 et 35 ans, mais vaut : " + age);

			Assertions.assertTrue(prenomDisponiblePourGenre(etudiant));
			Assertions.assertTrue(estDansLesListes(etudiant.getNom(), DataGenUtils.NOMS_FAMILLE, DataGenUtils.NOMS_AFR));
		}
	}

	@Test
	void controllerReturnsInitializedEtudiants() {
		Assertions.assertTrue(etudiantController.getAll().stream()
				.anyMatch(etudiant -> etudiant.getDateModification() != null));
	}

	@Test
	void controllerReturnsNullWhenEtudiantDoesNotExist() {
		Assertions.assertNull(etudiantController.getById(-1));
	}

	private boolean prenomDisponiblePourGenre(Etudiant etudiant) {
		return etudiant.getGenre() == Genre.MASCULIN
				? estDansLesListes(etudiant.getPrenom(), DataGenUtils.PRENOMS_MASCULINS, DataGenUtils.PRENOMS_H_AFR)
				: estDansLesListes(etudiant.getPrenom(), DataGenUtils.PRENOMS_FEMININS, DataGenUtils.PRENOMS_F_AFR);
	}

	private boolean estDansLesListes(String valeur, String[]... listes) {
		return Arrays.stream(listes)
				.flatMap(Arrays::stream)
				.anyMatch(candidat -> candidat.trim().equals(valeur));
	}

}
