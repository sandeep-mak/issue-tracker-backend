/*
 * Copyright 2002-2017 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.sandeep.issuetracker.service.clinicService;

import com.sandeep.issuetracker.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.samples.petclinic.model.*;
import com.sandeep.issuetracker.service.ClinicService;
import com.sandeep.issuetracker.util.EntityUtils;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * <p> Base class for {@link ClinicService} integration tests. </p> <p> Subclasses should specify Spring context
 * configuration using {@link ContextConfiguration @ContextConfiguration} annotation </p> <p>
 * AbstractclinicServiceTests and its subclasses benefit from the following services provided by the Spring
 * TestContext Framework: </p> <ul> <li><strong>Spring IoC container caching</strong> which spares us unnecessary set up
 * time between test execution.</li> <li><strong>Dependency Injection</strong> of test fixture instances, meaning that
 * we don't need to perform application context lookups. See the use of {@link Autowired @Autowired} on the <code>{@link
 * AbstractClinicServiceTests#clinicService clinicService}</code> instance variable, which uses autowiring <em>by
 * type</em>. <li><strong>Transaction management</strong>, meaning each test method is executed in its own transaction,
 * which is automatically rolled back by default. Thus, even if tests insert or otherwise change database state, there
 * is no need for a teardown or cleanup script. <li> An {@link org.springframework.context.ApplicationContext
 * ApplicationContext} is also inherited and can be used for explicit bean lookup if necessary. </li> </ul>
 *
 * @author Ken Krebs
 * @author Rod Johnson
 * @author Juergen Hoeller
 * @author Sam Brannen
 * @author Michael Isvy
 * @author Vitaliy Fedoriv
 */
abstract class AbstractClinicServiceTests {

    @Autowired
    protected ClinicService clinicService;

    @Test
    void shouldFindOwnersByLastName() {
        Collection<Reporter> reporters = this.clinicService.findOwnerByLastName("Davis");
        assertThat(reporters.size()).isEqualTo(2);

        reporters = this.clinicService.findOwnerByLastName("Daviss");
        assertThat(reporters.isEmpty()).isTrue();
    }

    @Test
    void shouldFindSingleOwnerWithPet() {
        Reporter reporter = this.clinicService.findOwnerById(1);
        assertThat(reporter.getLastName()).startsWith("Franklin");
        assertThat(reporter.getPets().size()).isEqualTo(1);
        assertThat(reporter.getPets().get(0).getType()).isNotNull();
        assertThat(reporter.getPets().get(0).getType().getName()).isEqualTo("cat");
    }

    @Test
    @Transactional
    void shouldInsertOwner() {
        Collection<Reporter> reporters = this.clinicService.findOwnerByLastName("Schultz");
        int found = reporters.size();

        Reporter reporter = new Reporter();
        reporter.setFirstName("Sam");
        reporter.setLastName("Schultz");
        reporter.setAddress("4, Evans Street");
        reporter.setCity("Wollongong");
        reporter.setTelephone("4444444444");
        this.clinicService.saveOwner(reporter);
        assertThat(reporter.getId().longValue()).isNotEqualTo(0);
        assertThat(reporter.getPet("null value")).isNull();
        reporters = this.clinicService.findOwnerByLastName("Schultz");
        assertThat(reporters.size()).isEqualTo(found + 1);
    }

    @Test
    @Transactional
    void shouldUpdateOwner() {
        Reporter reporter = this.clinicService.findOwnerById(1);
        String oldLastName = reporter.getLastName();
        String newLastName = oldLastName + "X";

        reporter.setLastName(newLastName);
        this.clinicService.saveOwner(reporter);

        // retrieving new name from database
        reporter = this.clinicService.findOwnerById(1);
        assertThat(reporter.getLastName()).isEqualTo(newLastName);
    }

    @Test
    void shouldFindPetWithCorrectId() {
        Issue issue7 = this.clinicService.findPetById(7);
        assertThat(issue7.getName()).startsWith("Samantha");
        assertThat(issue7.getOwner().getFirstName()).isEqualTo("Jean");

    }

//    @Test
//    void shouldFindAllPetTypes() {
//        Collection<PetType> petTypes = this.clinicService.findPetTypes();
//
//        PetType petType1 = EntityUtils.getById(petTypes, PetType.class, 1);
//        assertThat(petType1.getName()).isEqualTo("cat");
//        PetType petType4 = EntityUtils.getById(petTypes, PetType.class, 4);
//        assertThat(petType4.getName()).isEqualTo("snake");
//    }

    @Test
    @Transactional
    void shouldInsertPetIntoDatabaseAndGenerateId() {
        Reporter reporter6 = this.clinicService.findOwnerById(6);
        int found = reporter6.getPets().size();

        Issue issue = new Issue();
        issue.setName("bowser");
        Collection<PetType> types = this.clinicService.findPetTypes();
        issue.setType(EntityUtils.getById(types, PetType.class, 2));
        issue.setBirthDate(LocalDate.now());
        reporter6.addPet(issue);
        assertThat(reporter6.getPets().size()).isEqualTo(found + 1);

        this.clinicService.savePet(issue);
        this.clinicService.saveOwner(reporter6);

        reporter6 = this.clinicService.findOwnerById(6);
        assertThat(reporter6.getPets().size()).isEqualTo(found + 1);
        // checks that id has been generated
        assertThat(issue.getId()).isNotNull();
    }

    @Test
    @Transactional
    void shouldUpdatePetName() throws Exception {
        Issue issue7 = this.clinicService.findPetById(7);
        String oldName = issue7.getName();

        String newName = oldName + "X";
        issue7.setName(newName);
        this.clinicService.savePet(issue7);

        issue7 = this.clinicService.findPetById(7);
        assertThat(issue7.getName()).isEqualTo(newName);
    }

    @Test
    void shouldFindVets() {
        Collection<Vet> vets = this.clinicService.findVets();

        Vet vet = EntityUtils.getById(vets, Vet.class, 3);
        assertThat(vet.getLastName()).isEqualTo("Douglas");
        assertThat(vet.getNrOfSpecialties()).isEqualTo(2);
        assertThat(vet.getSpecialties().get(0).getName()).isEqualTo("dentistry");
        assertThat(vet.getSpecialties().get(1).getName()).isEqualTo("surgery");
    }

    @Test
    @Transactional
    void shouldAddNewVisitForPet() {
        Issue issue7 = this.clinicService.findPetById(7);
        int found = issue7.getVisits().size();
        Comment comment = new Comment();
        issue7.addVisit(comment);
        comment.setDescription("test");
        this.clinicService.saveVisit(comment);
        this.clinicService.savePet(issue7);

        issue7 = this.clinicService.findPetById(7);
        assertThat(issue7.getVisits().size()).isEqualTo(found + 1);
        assertThat(comment.getId()).isNotNull();
    }

    @Test
       void shouldFindVisitsByPetId() throws Exception {
        Collection<Comment> comments = this.clinicService.findVisitsByPetId(7);
        assertThat(comments.size()).isEqualTo(2);
        Comment[] commentArr = comments.toArray(new Comment[comments.size()]);
        assertThat(commentArr[0].getPet()).isNotNull();
        assertThat(commentArr[0].getDate()).isNotNull();
        assertThat(commentArr[0].getPet().getId()).isEqualTo(7);
    }

    @Test
    void shouldFindAllPets(){
        Collection<Issue> issues = this.clinicService.findAllPets();
        Issue issue1 = EntityUtils.getById(issues, Issue.class, 1);
        assertThat(issue1.getName()).isEqualTo("Leo");
        Issue issue3 = EntityUtils.getById(issues, Issue.class, 3);
        assertThat(issue3.getName()).isEqualTo("Rosy");
    }

    @Test
    @Transactional
    void shouldDeletePet(){
        Issue issue = this.clinicService.findPetById(1);
        this.clinicService.deletePet(issue);
        try {
            issue = this.clinicService.findPetById(1);
		} catch (Exception e) {
			issue = null;
		}
        assertThat(issue).isNull();
    }

    @Test
    void shouldFindVisitDyId(){
    	Comment comment = this.clinicService.findVisitById(1);
    	assertThat(comment.getId()).isEqualTo(1);
    	assertThat(comment.getPet().getName()).isEqualTo("Samantha");
    }

    @Test
    void shouldFindAllVisits(){
        Collection<Comment> comments = this.clinicService.findAllVisits();
        Comment comment1 = EntityUtils.getById(comments, Comment.class, 1);
        assertThat(comment1.getPet().getName()).isEqualTo("Samantha");
        Comment comment3 = EntityUtils.getById(comments, Comment.class, 3);
        assertThat(comment3.getPet().getName()).isEqualTo("Max");
    }

    @Test
    @Transactional
    void shouldInsertVisit() {
        Collection<Comment> comments = this.clinicService.findAllVisits();
        int found = comments.size();

        Issue issue = this.clinicService.findPetById(1);

        Comment comment = new Comment();
        comment.setPet(issue);
        comment.setDate(LocalDate.now());
        comment.setDescription("new visit");


        this.clinicService.saveVisit(comment);
        assertThat(comment.getId().longValue()).isNotEqualTo(0);

        comments = this.clinicService.findAllVisits();
        assertThat(comments.size()).isEqualTo(found + 1);
    }

    @Test
    @Transactional
    void shouldUpdateVisit(){
    	Comment comment = this.clinicService.findVisitById(1);
    	String oldDesc = comment.getDescription();
        String newDesc = oldDesc + "X";
        comment.setDescription(newDesc);
        this.clinicService.saveVisit(comment);
        comment = this.clinicService.findVisitById(1);
        assertThat(comment.getDescription()).isEqualTo(newDesc);
    }

    @Test
    @Transactional
    void shouldDeleteVisit(){
    	Comment comment = this.clinicService.findVisitById(1);
        this.clinicService.deleteVisit(comment);
        try {
        	comment = this.clinicService.findVisitById(1);
		} catch (Exception e) {
			comment = null;
		}
        assertThat(comment).isNull();
    }

    @Test
    void shouldFindVetDyId(){
    	Vet vet = this.clinicService.findVetById(1);
    	assertThat(vet.getFirstName()).isEqualTo("James");
    	assertThat(vet.getLastName()).isEqualTo("Carter");
    }

    @Test
    @Transactional
    void shouldInsertVet() {
        Collection<Vet> vets = this.clinicService.findAllVets();
        int found = vets.size();

        Vet vet = new Vet();
        vet.setFirstName("John");
        vet.setLastName("Dow");

        this.clinicService.saveVet(vet);
        assertThat(vet.getId().longValue()).isNotEqualTo(0);

        vets = this.clinicService.findAllVets();
        assertThat(vets.size()).isEqualTo(found + 1);
    }

    @Test
    @Transactional
    void shouldUpdateVet(){
    	Vet vet = this.clinicService.findVetById(1);
    	String oldLastName = vet.getLastName();
        String newLastName = oldLastName + "X";
        vet.setLastName(newLastName);
        this.clinicService.saveVet(vet);
        vet = this.clinicService.findVetById(1);
        assertThat(vet.getLastName()).isEqualTo(newLastName);
    }

    @Test
    @Transactional
    void shouldDeleteVet(){
    	Vet vet = this.clinicService.findVetById(1);
        this.clinicService.deleteVet(vet);
        try {
        	vet = this.clinicService.findVetById(1);
		} catch (Exception e) {
			vet = null;
		}
        assertThat(vet).isNull();
    }

    @Test
    void shouldFindAllOwners(){
        Collection<Reporter> reporters = this.clinicService.findAllOwners();
        Reporter reporter1 = EntityUtils.getById(reporters, Reporter.class, 1);
        assertThat(reporter1.getFirstName()).isEqualTo("George");
        Reporter reporter3 = EntityUtils.getById(reporters, Reporter.class, 3);
        assertThat(reporter3.getFirstName()).isEqualTo("Eduardo");
    }

    @Test
    @Transactional
    void shouldDeleteOwner(){
    	Reporter reporter = this.clinicService.findOwnerById(1);
        this.clinicService.deleteOwner(reporter);
        try {
        	reporter = this.clinicService.findOwnerById(1);
		} catch (Exception e) {
			reporter = null;
		}
        assertThat(reporter).isNull();
    }

    @Test
    void shouldFindPetTypeById(){
    	PetType petType = this.clinicService.findPetTypeById(1);
    	assertThat(petType.getName()).isEqualTo("cat");
    }

    @Test
    void shouldFindAllPetTypes(){
        Collection<PetType> petTypes = this.clinicService.findAllPetTypes();
        PetType petType1 = EntityUtils.getById(petTypes, PetType.class, 1);
        assertThat(petType1.getName()).isEqualTo("cat");
        PetType petType3 = EntityUtils.getById(petTypes, PetType.class, 3);
        assertThat(petType3.getName()).isEqualTo("lizard");
    }

    @Test
    @Transactional
    void shouldInsertPetType() {
        Collection<PetType> petTypes = this.clinicService.findAllPetTypes();
        int found = petTypes.size();

        PetType petType = new PetType();
        petType.setName("tiger");

        this.clinicService.savePetType(petType);
        assertThat(petType.getId().longValue()).isNotEqualTo(0);

        petTypes = this.clinicService.findAllPetTypes();
        assertThat(petTypes.size()).isEqualTo(found + 1);
    }

    @Test
    @Transactional
    void shouldUpdatePetType(){
    	PetType petType = this.clinicService.findPetTypeById(1);
    	String oldLastName = petType.getName();
        String newLastName = oldLastName + "X";
        petType.setName(newLastName);
        this.clinicService.savePetType(petType);
        petType = this.clinicService.findPetTypeById(1);
        assertThat(petType.getName()).isEqualTo(newLastName);
    }

    @Test
    @Transactional
    void shouldDeletePetType(){
    	PetType petType = this.clinicService.findPetTypeById(1);
        this.clinicService.deletePetType(petType);
        clearCache();
        try {
        	petType = this.clinicService.findPetTypeById(1);
		} catch (Exception e) {
			petType = null;
		}
        assertThat(petType).isNull();
    }

    @Test
    void shouldFindSpecialtyById(){
    	Specialty specialty = this.clinicService.findSpecialtyById(1);
    	assertThat(specialty.getName()).isEqualTo("radiology");
    }

    @Test
    void shouldFindAllSpecialtys(){
        Collection<Specialty> specialties = this.clinicService.findAllSpecialties();
        Specialty specialty1 = EntityUtils.getById(specialties, Specialty.class, 1);
        assertThat(specialty1.getName()).isEqualTo("radiology");
        Specialty specialty3 = EntityUtils.getById(specialties, Specialty.class, 3);
        assertThat(specialty3.getName()).isEqualTo("dentistry");
    }

    @Test
    @Transactional
    void shouldInsertSpecialty() {
        Collection<Specialty> specialties = this.clinicService.findAllSpecialties();
        int found = specialties.size();

        Specialty specialty = new Specialty();
        specialty.setName("dermatologist");

        this.clinicService.saveSpecialty(specialty);
        assertThat(specialty.getId().longValue()).isNotEqualTo(0);

        specialties = this.clinicService.findAllSpecialties();
        assertThat(specialties.size()).isEqualTo(found + 1);
    }

    @Test
    @Transactional
    void shouldUpdateSpecialty(){
    	Specialty specialty = this.clinicService.findSpecialtyById(1);
    	String oldLastName = specialty.getName();
        String newLastName = oldLastName + "X";
        specialty.setName(newLastName);
        this.clinicService.saveSpecialty(specialty);
        specialty = this.clinicService.findSpecialtyById(1);
        assertThat(specialty.getName()).isEqualTo(newLastName);
    }

    @Test
    @Transactional
    void shouldDeleteSpecialty(){
        Specialty specialty = new Specialty();
        specialty.setName("test");
        this.clinicService.saveSpecialty(specialty);
        Integer specialtyId = specialty.getId();
        assertThat(specialtyId).isNotNull();
    	specialty = this.clinicService.findSpecialtyById(specialtyId);
        assertThat(specialty).isNotNull();
        this.clinicService.deleteSpecialty(specialty);
        try {
        	specialty = this.clinicService.findSpecialtyById(specialtyId);
		} catch (Exception e) {
			specialty = null;
		}
        assertThat(specialty).isNull();
    }

    @Test
    @Transactional
    void shouldFindSpecialtiesByNameIn() {
        Specialty specialty1 = new Specialty();
        specialty1.setName("radiology");
        specialty1.setId(1);
        Specialty specialty2 = new Specialty();
        specialty2.setName("surgery");
        specialty2.setId(2);
        Specialty specialty3 = new Specialty();
        specialty3.setName("dentistry");
        specialty3.setId(3);
        List<Specialty> expectedSpecialties = List.of(specialty1, specialty2, specialty3);
        Set<String> specialtyNames = expectedSpecialties.stream()
            .map(Specialty::getName)
            .collect(Collectors.toSet());
        Collection<Specialty> actualSpecialties = this.clinicService.findSpecialtiesByNameIn(specialtyNames);
        assertThat(actualSpecialties).isNotNull();
        assertThat(actualSpecialties.size()).isEqualTo(expectedSpecialties.size());
        for (Specialty expected : expectedSpecialties) {
            assertThat(actualSpecialties.stream()
                .anyMatch(
                    actual -> actual.getName().equals(expected.getName())
                    && actual.getId().equals(expected.getId()))).isTrue();
        }
    }

    void clearCache() {}
}
