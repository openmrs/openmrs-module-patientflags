/**
 * The contents of this file are subject to the OpenMRS Public License
 * Version 1.0 (the "License"); you may not use this file except in
 * compliance with the License. You may obtain a copy of the License at
 * http://license.openmrs.org
 *
 * Software distributed under the License is distributed on an "AS IS"
 * basis, WITHOUT WARRANTY OF ANY KIND, either express or implied. See the
 * License for the specific language governing rights and limitations
 * under the License.
 *
 * Copyright (C) OpenMRS, LLC.  All Rights Reserved.
 */
package org.openmrs.module.patientflags.web.rest.resources;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.junit.Test;
import org.openmrs.module.webservices.rest.web.resource.impl.DelegatingResourceDescription;

public class PatientFlagResourceTest {

	private static final Set<String> EXPECTED_PROPERTIES = new HashSet<String>(Arrays.asList("patient", "flag", "message"));

	private final PatientFlagResource resource = new PatientFlagResource();

	@Test
	public void getCreatableProperties_shouldReturnPatientFlagAndMessage() {
		DelegatingResourceDescription creatableProperties = resource.getCreatableProperties();

		assertEquals(EXPECTED_PROPERTIES, creatableProperties.getProperties().keySet());
	}

	@Test
	public void getUpdatableProperties_shouldReturnPatientFlagAndMessage() {
		DelegatingResourceDescription updatableProperties = resource.getUpdatableProperties();

		assertEquals(EXPECTED_PROPERTIES, updatableProperties.getProperties().keySet());
	}
}
