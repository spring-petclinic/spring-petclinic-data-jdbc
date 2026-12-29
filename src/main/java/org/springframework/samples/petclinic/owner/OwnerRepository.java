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

import java.util.Collection;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 * Repository class for <code>Owner</code> domain objects All method names are compliant with Spring Data naming
 * conventions so this interface can easily be extended for Spring Data See here: <a href=
 * "https://docs.spring.io/spring-data/jpa/reference/repositories/query-methods-details.html#repositories.query-methods.query-creation">Query
 * Creation</a>
 *
 * @author Ken Krebs
 * @author Juergen Hoeller
 * @author Sam Brannen
 * @author Michael Isvy
 * @author Maciej Walkowiak
 */
public interface OwnerRepository extends Repository<Owner, Integer> {

	/**
	 * Retrieve {@link Owner}s from the data store by last name, returning all owners whose last name <i>starts</i> with
	 * the given name.
	 *
	 * @param lastName Value to search for
	 * @return a Collection of matching {@link Owner}s (or an empty Collection if none found)
	 */
	@Query("SELECT * FROM owner WHERE last_name LIKE concat(:lastName,'%')")
	@Transactional(readOnly = true)
	Collection<Owner> findByLastName(@Param("lastName") String lastName);

	/**
	 * Retrieve {@link Owner}s from the data store by last name with pagination, returning all owners whose last name
	 * <i>starts</i> with the given name.
	 *
	 * @param lastName Value to search for
	 * @param pageable Pagination information
	 * @return a Page of matching {@link Owner}s
	 */
	@Transactional(readOnly = true)
	Page<Owner> findByLastNameStartingWith(String lastName, Pageable pageable);

	/**
	 * Retrieve an {@link Owner} from the data store by id.
	 *
	 * @param id the id to search for
	 * @return an {@link Optional} containing the {@link Owner} if found
	 */
	@Transactional(readOnly = true)
	Optional<Owner> findById(Integer id);

	/**
	 * Save an {@link Owner} to the data store, either inserting or updating it.
	 *
	 * @param owner the {@link Owner} to save
	 */
	void save(Owner owner);

}
