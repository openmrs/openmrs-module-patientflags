package org.openmrs.module.patientflags.web.rest.resources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.openmrs.Person;
import org.openmrs.PersonName;
import org.openmrs.User;
import org.openmrs.api.APIAuthenticationException;
import org.openmrs.api.context.Context;
import org.openmrs.api.context.ContextAuthenticationException;
import org.openmrs.module.patientflags.PatientFlag;
import org.openmrs.module.patientflags.PatientFlagsConstants;
import org.openmrs.module.patientflags.api.FlagService;
import org.openmrs.module.webservices.rest.SimpleObject;
import org.openmrs.module.webservices.rest.web.RequestContext;
import org.openmrs.module.webservices.rest.web.api.RestService;
import org.openmrs.module.webservices.rest.web.resource.impl.DelegatingResourceDescription;
import org.openmrs.web.test.BaseModuleWebContextSensitiveTest;
import org.springframework.mock.web.MockHttpServletRequest;

/**
 * Tests the requests the patient flags UI sends to /patientflags/patientflag: editing a patient flag,
 * turning it on ({"voided": false}) and off (DELETE), and creating one.
 */
public class PatientFlagResourceTest extends BaseModuleWebContextSensitiveTest {

	private static final String TEST_DATASET_FILE = "org/openmrs/module/patientflags/include/patientflagtest-dataset.xml";

	// patient 1's DRUG FLAG, on
	private static final String ACTIVE_PATIENT_FLAG_UUID = "7d89924e-e8df-4553-a956-95de80529735";

	// patient 2's DRUG FLAG, turned off
	private static final String TURNED_OFF_PATIENT_FLAG_UUID = "7d89924e-e8df-4543-a956-95de80529735";

	private static final String PATIENT_2_UUID = "da7f524f-27ce-4bb2-86d6-6d1d05312bd5";

	private static final String FOOD_FLAG_UUID = "da7f524f-28ce-4bb2-86d6-6d1d05312bd5";

	private PatientFlagResource resource;

	private FlagService flagService;

	private RequestContext context;

	@Before
	public void setUp() throws Exception {
		executeDataSet(TEST_DATASET_FILE);
		resource = (PatientFlagResource) Context.getService(RestService.class).getResourceBySupportedClass(
		    PatientFlag.class);
		flagService = Context.getService(FlagService.class);
		context = new RequestContext();
		context.setRequest(new MockHttpServletRequest());
	}

	@Test
	public void getCreatableProperties_shouldReturnPatientFlagAndMessage() {
		DelegatingResourceDescription description = resource.getCreatableProperties();

		assertTrue(description.getProperties().containsKey("patient"));
		assertTrue(description.getProperties().containsKey("flag"));
		assertTrue(description.getProperties().containsKey("message"));
	}

	@Test
	public void getUpdatableProperties_shouldReturnMessage() {
		DelegatingResourceDescription description = resource.getUpdatableProperties();

		assertTrue(description.getProperties().containsKey("message"));
	}

	@Test
	public void update_shouldChangeTheMessageOfAPatientFlag() {
		resource.update(ACTIVE_PATIENT_FLAG_UUID, new SimpleObject().add("message", "New message"), context);

		PatientFlag patientFlag = flagService.getPatientFlagByUuid(ACTIVE_PATIENT_FLAG_UUID);
		assertEquals("New message", patientFlag.getMessage());
		assertFalse(patientFlag.getVoided());
	}

	/**
	 * The patient flags UI turns a flag on with POST {"voided": false}
	 */
	@Test
	public void update_shouldTurnOnATurnedOffPatientFlag() {
		PatientFlag before = flagService.getPatientFlagByUuid(TURNED_OFF_PATIENT_FLAG_UUID);
		assertTrue(before.getVoided());

		resource.update(TURNED_OFF_PATIENT_FLAG_UUID, new SimpleObject().add("voided", false), context);

		PatientFlag patientFlag = flagService.getPatientFlagByUuid(TURNED_OFF_PATIENT_FLAG_UUID);
		assertFalse(patientFlag.getVoided());
		assertNull(patientFlag.getVoidedBy());
		assertNull(patientFlag.getDateVoided());
		assertNull(patientFlag.getVoidReason());
	}

	/**
	 * The patient flags UI turns a flag off with DELETE
	 */
	@Test
	public void delete_shouldTurnOffAPatientFlag() {
		resource.delete(ACTIVE_PATIENT_FLAG_UUID, "turned off", context);

		PatientFlag patientFlag = flagService.getPatientFlagByUuid(ACTIVE_PATIENT_FLAG_UUID);
		assertTrue(patientFlag.getVoided());
		assertNotNull(patientFlag.getVoidedBy());
		assertNotNull(patientFlag.getDateVoided());
		assertEquals("turned off", patientFlag.getVoidReason());
	}

	@Test
	public void delete_shouldLeaveATurnedOffPatientFlagOff() {
		resource.delete(TURNED_OFF_PATIENT_FLAG_UUID, "turned off again", context);

		assertTrue(flagService.getPatientFlagByUuid(TURNED_OFF_PATIENT_FLAG_UUID).getVoided());
	}

	@Test
	public void update_shouldTurnOnAPatientFlagThatWasTurnedOffWithDelete() {
		resource.delete(ACTIVE_PATIENT_FLAG_UUID, "turned off", context);

		resource.update(ACTIVE_PATIENT_FLAG_UUID, new SimpleObject().add("voided", false), context);

		PatientFlag patientFlag = flagService.getPatientFlagByUuid(ACTIVE_PATIENT_FLAG_UUID);
		assertFalse(patientFlag.getVoided());
		assertNull(patientFlag.getVoidedBy());
		assertNull(patientFlag.getVoidReason());
	}

	@Test
	public void create_shouldCreateAPatientFlag() {
		SimpleObject properties = new SimpleObject().add("patient", PATIENT_2_UUID).add("flag", FOOD_FLAG_UUID)
		        .add("message", "Food allergy");

		SimpleObject created = (SimpleObject) resource.create(properties, context);

		PatientFlag patientFlag = flagService.getPatientFlagByUuid((String) created.get("uuid"));
		assertNotNull(patientFlag);
		assertEquals(PATIENT_2_UUID, patientFlag.getPatient().getUuid());
		assertEquals(FOOD_FLAG_UUID, patientFlag.getFlag().getUuid());
		assertEquals("Food allergy", patientFlag.getMessage());
		assertFalse(patientFlag.getVoided());
	}

	@Test
	@SuppressWarnings("unchecked")
	public void search_shouldReturnTheFlagsOfAPatientIncludingTurnedOffOnes() {
		context.setRequest(withParameter("patient", PATIENT_2_UUID));

		SimpleObject result = (SimpleObject) resource.search(context);

		List<SimpleObject> results = (List<SimpleObject>) result.get("results");
		assertEquals(1, results.size());
		assertEquals(TURNED_OFF_PATIENT_FLAG_UUID, results.get(0).get("uuid"));
	}

	@Test(expected = UnsupportedOperationException.class)
	public void purge_shouldNotBeSupported() {
		resource.purge(ACTIVE_PATIENT_FLAG_UUID, context);
	}

	@Test
	public void update_shouldRequireManagePatientFlagsToChangeTheMessage() {
		becomeUserWhoCanOnlyViewPatientFlags();
		
		assertNotAllowed(() -> resource.update(ACTIVE_PATIENT_FLAG_UUID, new SimpleObject().add("message", "New message"),
		    context));
		
		authenticateAsAdmin();
		assertEquals("Test", flagService.getPatientFlagByUuid(ACTIVE_PATIENT_FLAG_UUID).getMessage());
	}
	
	@Test
	public void update_shouldRequireManagePatientFlagsToTurnOnAPatientFlag() {
		becomeUserWhoCanOnlyViewPatientFlags();
		
		assertNotAllowed(() -> resource.update(TURNED_OFF_PATIENT_FLAG_UUID, new SimpleObject().add("voided", false),
		    context));
		
		authenticateAsAdmin();
		assertTrue(flagService.getPatientFlagByUuid(TURNED_OFF_PATIENT_FLAG_UUID).getVoided());
	}
	
	@Test
	public void update_shouldRequireManagePatientFlagsToTurnOffAPatientFlag() {
		becomeUserWhoCanOnlyViewPatientFlags();
		
		assertNotAllowed(() -> resource.update(ACTIVE_PATIENT_FLAG_UUID, new SimpleObject().add("voided", true), context));
		
		authenticateAsAdmin();
		assertFalse(flagService.getPatientFlagByUuid(ACTIVE_PATIENT_FLAG_UUID).getVoided());
	}
	
	@Test
	public void delete_shouldRequireManagePatientFlags() {
		becomeUserWhoCanOnlyViewPatientFlags();
		
		assertNotAllowed(() -> resource.delete(ACTIVE_PATIENT_FLAG_UUID, "turned off", context));
		
		authenticateAsAdmin();
		assertFalse(flagService.getPatientFlagByUuid(ACTIVE_PATIENT_FLAG_UUID).getVoided());
	}
	
	@Test
	public void create_shouldRequireManagePatientFlags() {
		becomeUserWhoCanOnlyViewPatientFlags();
		Context.addProxyPrivilege("Get Patients");
		Context.addProxyPrivilege(PatientFlagsConstants.PRIV_VIEW_FLAGS);
		SimpleObject properties = new SimpleObject().add("patient", PATIENT_2_UUID).add("flag", FOOD_FLAG_UUID)
		        .add("message", "Food allergy");
		
		assertNotAllowed(() -> resource.create(properties, context));
	}
	
	@Test
	public void update_shouldAllowAUserWhoCanManagePatientFlags() {
		becomeUserWhoCanOnlyViewPatientFlags();
		Context.addProxyPrivilege(PatientFlagsConstants.PRIV_MANAGE_PATIENT_FLAGS);
		
		resource.update(TURNED_OFF_PATIENT_FLAG_UUID, new SimpleObject().add("voided", false), context);
		
		authenticateAsAdmin();
		assertFalse(flagService.getPatientFlagByUuid(TURNED_OFF_PATIENT_FLAG_UUID).getVoided());
	}
	
	/**
	 * Becomes a new user with no roles, who is then given only the View Patient Flags privilege
	 */
	private void becomeUserWhoCanOnlyViewPatientFlags() {
		Person person = new Person();
		person.setGender("F");
		person.addName(new PersonName("View", null, "Only"));
		User user = new User(person);
		user.setUsername("viewonly");
		Context.getUserService().createUser(user, "Viewonly123");
		
		Context.becomeUser(user.getSystemId());
		Context.addProxyPrivilege(PatientFlagsConstants.PRIV_VIEW_PATIENT_FLAGS);
	}
	
	private void authenticateAsAdmin() {
		Context.removeProxyPrivilege(PatientFlagsConstants.PRIV_VIEW_PATIENT_FLAGS);
		Context.removeProxyPrivilege(PatientFlagsConstants.PRIV_MANAGE_PATIENT_FLAGS);
		Context.removeProxyPrivilege("Get Patients");
		Context.removeProxyPrivilege(PatientFlagsConstants.PRIV_VIEW_FLAGS);
		Context.logout();
		authenticate();
	}
	
	/**
	 * Core throws ContextAuthenticationException or APIAuthenticationException, depending on its version
	 */
	private static void assertNotAllowed(Runnable request) {
		try {
			request.run();
			fail("expected the request to be refused for lack of a privilege");
		}
		catch (APIAuthenticationException | ContextAuthenticationException expected) {
			// refused
		}
	}
	
	private static MockHttpServletRequest withParameter(String name, String value) {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addParameter(name, value);
		return request;
	}
}
