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

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.samples.petclinic.visit.VisitRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Test class for {@link OwnerController}
 *
 * @author Colin But
 */
@WebMvcTest(OwnerController.class)
public class OwnerControllerTests {

	private static final int TEST_OWNER_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OwnerRepository owners;

	@MockitoBean
	private PetRepository pets;

	@MockitoBean
	private VisitRepository visits;

	private Owner george;

	@BeforeEach
	public void setup() {
		george = new Owner();
		george.setId(TEST_OWNER_ID);
		george.setFirstName("George");
		george.setLastName("Franklin");
		george.setAddress("110 W. Liberty St.");
		george.setCity("Madison");
		george.setTelephone("6085551023");
		given(this.owners.findById(TEST_OWNER_ID)).willReturn(Optional.of(george));
		given(this.owners.findByLastNameStartingWith(eq(""), any(Pageable.class)))
				.willReturn(new PageImpl<>(List.of(george, new Owner())));
		given(this.owners.findByLastNameStartingWith(eq("Franklin"), any(Pageable.class)))
				.willReturn(new PageImpl<>(List.of(george)));
		given(this.owners.findByLastNameStartingWith(eq("Unknown Surname"), any(Pageable.class))).willReturn(Page.empty());
	}

	@Test
	public void testInitCreationForm() throws Exception {
		mockMvc.perform(get("/owners/new")).andExpect(status().isOk()).andExpect(model().attributeExists("owner"))
				.andExpect(view().name("owners/createOrUpdateOwnerForm"));
	}

	@Test
	public void testProcessCreationFormSuccess() throws Exception {
		mockMvc
				.perform(post("/owners/new").param("firstName", "Joe").param("lastName", "Bloggs")
						.param("address", "123 Caramel Street").param("city", "London").param("telephone", "1316761638"))
				.andExpect(status().is3xxRedirection()).andExpect(flash().attribute("message", "New Owner Created"));
	}

	@Test
	public void testProcessCreationFormHasErrors() throws Exception {
		mockMvc.perform(post("/owners/new").param("firstName", "Joe").param("lastName", "Bloggs").param("city", "London"))
				.andExpect(status().isOk()).andExpect(model().attributeHasErrors("owner"))
				.andExpect(model().attributeHasFieldErrors("owner", "address"))
				.andExpect(model().attributeHasFieldErrors("owner", "telephone"))
				.andExpect(view().name("owners/createOrUpdateOwnerForm"));
	}

	@Test
	public void testInitFindForm() throws Exception {
		mockMvc.perform(get("/owners/find")).andExpect(status().isOk()).andExpect(model().attributeExists("owner"))
				.andExpect(view().name("owners/findOwners"));
	}

	@Test
	public void testProcessFindFormSuccess() throws Exception {
		mockMvc.perform(get("/owners").param("page", "1")).andExpect(status().isOk())
				.andExpect(model().attributeExists("listOwners", "currentPage", "totalPages", "totalItems"))
				.andExpect(view().name("owners/ownersList"));
	}

	@Test
	public void testProcessFindFormByLastName() throws Exception {
		mockMvc.perform(get("/owners").param("page", "1").param("lastName", "Franklin"))
				.andExpect(status().is3xxRedirection()).andExpect(view().name("redirect:/owners/" + TEST_OWNER_ID));
	}

	@Test
	public void testProcessFindFormNoOwnersFound() throws Exception {
		mockMvc.perform(get("/owners").param("page", "1").param("lastName", "Unknown Surname")).andExpect(status().isOk())
				.andExpect(model().attributeHasFieldErrors("owner", "lastName"))
				.andExpect(model().attributeHasFieldErrorCode("owner", "lastName", "notFound"))
				.andExpect(view().name("owners/findOwners"));
	}

	@Test
	public void testProcessFindFormOutOfBoundsPageRedirects() throws Exception {
		mockMvc.perform(get("/owners").param("page", "99").param("lastName", "Franklin"))
				.andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/owners?page=1&lastName=Franklin"));
	}

	@Test
	public void testInitUpdateOwnerForm() throws Exception {
		mockMvc.perform(get("/owners/{ownerId}/edit", TEST_OWNER_ID)).andExpect(status().isOk())
				.andExpect(model().attributeExists("owner"))
				.andExpect(model().attribute("owner", hasProperty("lastName", is("Franklin"))))
				.andExpect(model().attribute("owner", hasProperty("firstName", is("George"))))
				.andExpect(model().attribute("owner", hasProperty("address", is("110 W. Liberty St."))))
				.andExpect(model().attribute("owner", hasProperty("city", is("Madison"))))
				.andExpect(model().attribute("owner", hasProperty("telephone", is("6085551023"))))
				.andExpect(view().name("owners/createOrUpdateOwnerForm"));
	}

	@Test
	public void testProcessUpdateOwnerFormSuccess() throws Exception {
		mockMvc
				.perform(post("/owners/{ownerId}/edit", TEST_OWNER_ID).param("firstName", "Joe").param("lastName", "Bloggs")
						.param("address", "123 Caramel Street").param("city", "London").param("telephone", "1616291589"))
				.andExpect(status().is3xxRedirection()).andExpect(view().name("redirect:/owners/{ownerId}"))
				.andExpect(flash().attribute("message", "Owner Values Updated"));
	}

	@Test
	public void testProcessUpdateOwnerFormHasErrors() throws Exception {
		mockMvc
				.perform(post("/owners/{ownerId}/edit", TEST_OWNER_ID).param("firstName", "Joe").param("lastName", "Bloggs")
						.param("address", "").param("city", "London").param("telephone", ""))
				.andExpect(status().isOk()).andExpect(model().attributeHasErrors("owner"))
				.andExpect(model().attributeHasFieldErrors("owner", "address"))
				.andExpect(model().attributeHasFieldErrors("owner", "telephone"))
				.andExpect(view().name("owners/createOrUpdateOwnerForm"));
	}

	@Test
	public void testShowOwner() throws Exception {
		mockMvc.perform(get("/owners/{ownerId}", TEST_OWNER_ID)).andExpect(status().isOk())
				.andExpect(model().attribute("owner", hasProperty("lastName", is("Franklin"))))
				.andExpect(model().attribute("owner", hasProperty("firstName", is("George"))))
				.andExpect(model().attribute("owner", hasProperty("address", is("110 W. Liberty St."))))
				.andExpect(model().attribute("owner", hasProperty("city", is("Madison"))))
				.andExpect(model().attribute("owner", hasProperty("telephone", is("6085551023"))))
				.andExpect(view().name("owners/ownerDetails"));
	}

}
