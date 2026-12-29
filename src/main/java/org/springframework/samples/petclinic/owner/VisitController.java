/*
 * Copyright 2012-2021 the original author or authors.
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
package org.springframework.samples.petclinic.owner;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;
import org.springframework.samples.petclinic.visit.Visit;
import org.springframework.samples.petclinic.visit.VisitRepository;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * @author Juergen Hoeller
 * @author Ken Krebs
 * @author Arjen Poutsma
 * @author Michael Isvy
 * @author Dave Syer
 * @author Maciej Walkowiak
 */
@Controller
class VisitController {

	private final VisitRepository visits;
	private final PetRepository pets;
	private final OwnerRepository owners;

	public VisitController(VisitRepository visits, PetRepository pets, OwnerRepository owners) {
		this.visits = visits;
		this.pets = pets;
		this.owners = owners;
	}

	@InitBinder
	public void setAllowedFields(WebDataBinder dataBinder) {
		dataBinder.setAllowedFields("date", "description");
	}

	/**
	 * Called before each and every @RequestMapping annotated method. 2 goals: - Make sure we always have fresh data -
	 * Since we do not use the session scope, make sure that Pet object always has an id (Even though id is not part of
	 * the form fields)
	 *
	 * @param ownerId - owner id
	 * @param petId - pet id
	 * @param model - model map
	 * @return Visit
	 */
	@ModelAttribute("visit")
	public Visit loadPetWithVisit(@PathVariable("ownerId") int ownerId, @PathVariable("petId") Integer petId,
			Map<String, Object> model) {
		var owner = this.owners.findById(ownerId).orElseThrow(() -> new IllegalArgumentException(
				"Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));
		var pet = this.pets.findById(petId);
		if (pet == null || !Objects.equals(pet.getOwner(), ownerId)) {
			throw new IllegalArgumentException("Pet with id " + petId + " not found for owner with id " + ownerId + ".");
		}
		model.put("pet", pet);
		model.put("petType", pet.getType() != null ? this.pets.findPetType(pet.getType()) : null);
		model.put("owner", owner);
		Visit visit = new Visit();
		visit.setPetId(petId);
		model.put("visit", visit);
		model.put("petVisits", this.visits.findByPetId(petId));
		return visit;
	}

	@ModelAttribute("minVisitDate")
	public LocalDate minVisitDate() {
		return LocalDate.now().plusDays(1);
	}

	// Spring MVC calls method loadPetWithVisit(...) before initNewVisitForm is called
	@GetMapping("/owners/{ownerId}/pets/{petId}/visits/new")
	public String initNewVisitForm() {
		return "pets/createOrUpdateVisitForm";
	}

	// Spring MVC calls method loadPetWithVisit(...) before processNewVisitForm is called
	@PostMapping("/owners/{ownerId}/pets/{petId}/visits/new")
	public String processNewVisitForm(@PathVariable("petId") Integer petId, @Valid Visit visit, BindingResult result,
			RedirectAttributes redirectAttributes) {
		if (visit.getDate() == null) {
			result.rejectValue("date", "required", "required");
		} else if (!visit.getDate().isAfter(LocalDate.now())) {
			result.rejectValue("date", "typeMismatch.visitDate");
		}

		if (result.hasErrors()) {
			return "pets/createOrUpdateVisitForm";
		}

		visit.setPetId(petId);
		this.visits.save(visit);
		redirectAttributes.addFlashAttribute("message", "Your visit has been booked");
		return "redirect:/owners/{ownerId}";
	}

}
