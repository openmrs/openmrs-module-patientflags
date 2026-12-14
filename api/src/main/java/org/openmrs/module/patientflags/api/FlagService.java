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
package org.openmrs.module.patientflags.api;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Future;

import org.openmrs.Cohort;
import org.openmrs.Patient;
import org.openmrs.Privilege;
import org.openmrs.Role;
import org.openmrs.annotation.Authorized;
import org.openmrs.api.APIException;
import org.openmrs.api.OpenmrsService;
import org.openmrs.api.db.DAOException;
import org.openmrs.module.patientflags.DisplayPoint;
import org.openmrs.module.patientflags.Flag;
import org.openmrs.module.patientflags.PatientFlag;
import org.openmrs.module.patientflags.PatientFlagsConstants;
import org.openmrs.module.patientflags.PatientFlagsProperties;
import org.openmrs.module.patientflags.Priority;
import org.openmrs.module.patientflags.Tag;
import org.openmrs.module.patientflags.filter.Filter;
import org.springframework.transaction.annotation.Transactional;

/**
 * Provides methods to access flag services
 */
@Transactional
public interface FlagService extends OpenmrsService {
	
	/**
	 * Service methods that operate on Flags
	 */
	
	/**
	 * Generates a list of all Flags that are triggers for the specified Patient
	 * 
	 * @param patient the patient to test
	 * @param context the evaluation context
	 * @return the list of Flags the Patient triggers
	 */
	@Transactional(readOnly = true)
	public List<Flag> generateFlagsForPatient(Patient patient, Map<Object, Object> context);
	
	/**
	 * Generates a list of Flags that are triggers for the specified Patient, filtering the Flags by
	 * the specified filter
	 * 
	 * @param patient the patient to test
	 * @param filter the filter to filter the Flags by
	 * @param context the evaluation context
	 * @return the list of Flags the Patient triggers
	 */
	@Transactional(readOnly = true)
	public List<Flag> generateFlagsForPatient(Patient patient, Filter filter, Map<Object, Object> context);
	
	/**
	 * Generates a list of Flags that are triggers for the specified Patient, filtered by Flags 
	 * Tagged for a specified location and role
	 * 
	 * @param patient the patient to test
	 * @param roles to filter tagged flags by
	 * @param displayPoint displayPoint to filter tagged flags by
	 * @param context the evaluation context
	 * @return the list of Flags the Patient triggers
	 */
	@Transactional(readOnly = true)
	public List<Flag> generateFlagsForPatient(Patient patient, Set<Role> roles, DisplayPoint displayPoint, Map<Object, Object> context);
	
	/**
	 * Generates a list of Flags that are triggers for the specified Patient, filtered by Flags 
	 * Tagged for a specified location and role
	 * 
	 * (This method is identical to generateFlagsForPatient(Patient,Set<Role>,DisplayPoint) except that
	 * it takes a display point name as a string, instead of an actual DisplayPoint object)
	 * 
	 * @param patient the patient to test
	 * @param roles to filter tagged flags by
	 * @param displayPointName name of the displayPoint (as a String) to filter tagged flags by
	 * @param context the evaluation context
	 * @return the list of Flags the Patient triggers
	 */
	@Transactional(readOnly = true)
	public List<Flag> generateFlagsForPatient(Patient patient, Set<Role> roles, String displayPointName, Map<Object, Object> context);
	
	/**
	 * Generates a list of all Patients that match the criteria of the specified Flag
	 * 
	 * @param flag the flag to test
	 * @param context the evaluation context
	 * @return the list of Patients who match the criteria of the Flag
	 */
	@Transactional(readOnly = true)
	@Authorized( { PatientFlagsConstants.PRIV_TEST_FLAGS })
	public Cohort getFlaggedPatients(Flag flag, Map<Object, Object> context);
	
	/**
	 * Generate a map of all Patients that match the criteria of the specific Flags
	 * 
	 * @param flags The flags for which patients are to be retrieved
	 * @param context the evaluation context
	 * @return a map of Patients and there corresponding flags
	 */
	@Transactional(readOnly = true)
	@Authorized( { PatientFlagsConstants.PRIV_TEST_FLAGS })
	public Cohort getFlaggedPatients(List<Flag> flags, Map<Object, Object> context);
	
	/**
	 * Generates a list of all Patient Flags in the database
	 * 
	 * @return a list of all the flags in the database
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public List<Flag> getAllFlags();
	
	/**
	 * Generates a list of all Patient Flags that match a certain filter
	 * 
	 * @param filter the filter to filter by
	 * @return a list of all flags that match the filter
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public List<Flag> getFlagsByFilter(Filter filter);
	
	/**
	 * Retrieve a specific Flag based on its flagId
	 * 
	 * @param flagId The ID of the flag  to retrieve
	 * @return the flag which matches the specific ID
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public Flag getFlag(Integer flagId);

	/**
	 * Retrieve a specific Flag based on its uuid
	 *
	 * @param uuid The uuid of the flag  to retrieve
	 * @return the flag which matches the specific uuid
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public Flag getFlagByUuid(String uuid);
	
	/**
	 * Retrieve a specific PatientFlag based on its uuid
	 *
	 * @param uuid The uuid of the patient flag  to retrieve
	 * @return the patient flag which matches the specific uuid
	 */
	@Transactional(readOnly = true)
	@Authorized( { PatientFlagsConstants.PRIV_VIEW_PATIENT_FLAGS })
	public PatientFlag getPatientFlagByUuid(String uuid);

	/**
	 * Retrieve a specific Flag based on its name
	 *
	 * @param name The name of the flag  to retrieve
	 * @return the flag which matches the specific name
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public Flag getFlagByName(String name);
	
	/**
	 * Adds or updates a specific flag in the database
	 * 
	 * @param flag the flag to add or update
	 */
	@Authorized( { PatientFlagsConstants.PRIV_MANAGE_FLAGS })
	public void saveFlag(Flag flag);
	
	/**
	 * Removes a specific flag from the database
	 * 
	 * @param flagId the flagId of the flag to remove
	 */
	@Authorized( { PatientFlagsConstants.PRIV_MANAGE_FLAGS })
	public void purgeFlag(Integer flagId);

	/**
	 * Retires a specific flag
	 *
	 * @param flag the flag to retire
	 * @param reason The reason for retiring the flag
	 */
	@Authorized( { PatientFlagsConstants.PRIV_MANAGE_FLAGS })
	public void retireFlag(Flag flag, String reason);
	
	/**
	 * Generates a list of all Patient Flag Tags
	 * 
	 * @return a list of all patient Tag in the database
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public List<Tag> getAllTags();
	
	/**
	 * Retrieve a specific Tag based on its tagId
	 * 
	 * @param tagId The ID of the tag  to retrieve
	 * @return the Tag which matches the specific ID
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public Tag getTag(Integer tagId);

	/**
	 * Retrieve a specific Tag based on its uuid
	 *
	 * @param uuid The uuid of the tag  to retrieve
	 * @return the Tag which matches the specific uuid
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public Tag getTagByUuid(String uuid);

	/**
	 * Retrieve a specific Tag based on its name
	 *
	 * @param name The name of the tag  to retrieve
	 * @return the Tag which matches the specific name
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public Tag getTagByName(String name);
	
	/**
	 * Retrieve a specific Tag based on its name string
	 * 
	 * @param name then name of tag (case-insensitive) to retrieve
	 * @return the Tag which matches the specific name
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public Tag getTag(String name);
	
	/**
	 * Adds or updates a specific Tag in the database
	 * 
	 * @param tag the Tag to add or update
	 */
	@Authorized( { PatientFlagsConstants.PRIV_MANAGE_FLAGS })
	public void saveTag(Tag tag);
	
	/**
	 * Removes a specific Tag from the database
	 * 
	 * @param tagId the tagId of the Tag to remove
	 */
	@Authorized( { PatientFlagsConstants.PRIV_MANAGE_FLAGS })
	public void purgeTag(Integer tagId);

	/**
	 * Retires a specific Tag
	 *
	 * @param tag The Tag to be retired
	 * @param reason The reason for retiring the flag
	 */
	@Authorized( { PatientFlagsConstants.PRIV_MANAGE_FLAGS })
	public void retireTag(Tag tag, String reason);
	
	/**
	 * Service methods that operate on Priorities
	 */
	
	/**
	 * Generates a list of all Patient Flag Priority
	 * 
	 * @return a list of all priorities in the database
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public List<Priority> getAllPriorities();
	
	/**
	 * Retrieve a specific Priority based on its priorityId
	 * 
	 * @param priorityId The priorityId for the priority to retrieve
	 * @return the Priority which matches the specific ID
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public Priority getPriority(Integer priorityId);

	/**
	 * Retrieve a specific Priority based on its uuid
	 *
	 * @param uuid The uuid of the priority  to retrieve
	 * @return the Priority which matches the specific uuid
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public Priority getPriorityByUuid(String uuid);

	/**
	 * Retrieve a specific Priority based on its name
	 *
	 * @param name The name of the priority  to retrieve
	 * @return the Priority which matches the specified name
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public Priority getPriorityByName(String name);
	
	/**
	 * Adds or updates a specific priority in the database
	 * 
	 * @param priority the priority to add or update
	 */
	@Authorized( { PatientFlagsConstants.PRIV_MANAGE_FLAGS })
	public void savePriority(Priority priority);

	/**
	 * Searches Flags from the Flag table by matching name, evaluator, enabled state or tags mapped.
	 * Any parameter can be null to skip the filter
	 *
	 * @param name name of flag
	 * @param evaluator type of evaluator
	 * @param enabled active/enabled flags only
	 * @param tags associated tags
	 * @return the list of flags matching specified criteria
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	List<Flag> searchFlags(String name, String evaluator, Boolean enabled, List<String> tags);

	/**
	 * Removes a specific priority from the database
	 * 
	 * @param priorityId the priorityId of the priority to remove
	 */
	@Authorized( { PatientFlagsConstants.PRIV_MANAGE_FLAGS })
	public void purgePriority(Integer priorityId);

	/**
	 * Removes a specific priority from the database
	 *
	 * @param priority the Priority to retire
	 * @param reason The reason for retiring the priority
	 */
	@Authorized( { PatientFlagsConstants.PRIV_MANAGE_FLAGS })
	public void retirePriority(Priority priority, String reason);
	
	/**
	 * Generates a list of all DisplayPoints
	 * 
	 * @return a list of all DisplayPoints in the database
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public List<DisplayPoint> getAllDisplayPoints();
	
	/**
	 * Retrieve a specific DisplayPoint based on its displayPointId
	 * 
	 * @param displayPointId
	 * @return the DisplayPoint which matches the specific ID
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public DisplayPoint getDisplayPoint(Integer displayPointId);

	/**
	 * Retrieve a specific DisplayPoint based on its uuid
	 *
	 * @param uuid The uuid of the DisplayPoint to retrieve
	 * @return the DisplayPoint which matches the specific uuid
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public DisplayPoint getDisplayPointByUuid(String uuid);
	
	/**
	 * Retrieve a specific DisplayPoint based on its name string
	 * 
	 * @param name then name of DisplayPoint (case-insensitive) to retrieve
	 * @return the DisplayPoint which matches the specific name
	 */
	@Transactional(readOnly = true)
	@Authorized(value = { "Manage Flags", "Test Flags" }, requireAll = false)
	public DisplayPoint getDisplayPoint(String name);
	
	/**
	 * Adds or updates a specific DisplayPoint in the database
	 * 
	 * @param displayPoint the DisplayPoint to add or update
	 */
	@Authorized( { PatientFlagsConstants.PRIV_MANAGE_FLAGS })
	public void saveDisplayPoint(DisplayPoint displayPoint);
	
	/**
	 * Removes a specific DisplayPoint from the database
	 * 
	 * @param displayPointId the DisplayPointId of the DisplayPoint to remove
	 */
	@Authorized( { PatientFlagsConstants.PRIV_MANAGE_FLAGS })
	public void purgeDisplayPoint(Integer displayPointId);
	
	/**
	 * Returns the current Patient Flags properties in a PatientFlagsProperties object
	 * 
	 * @return patientFlagProperties current Patient Flag properties
	 * @throws APIException
	 */
	@Transactional(readOnly = true)
	@Authorized( { PatientFlagsConstants.PRIV_MANAGE_FLAGS })
	public PatientFlagsProperties getPatientFlagsProperties();
	
	/**
	 * Saves Patient Flags properties to Global Properties
	 * 
	 * @param properties current Patient Flag properties
	 * @throws APIException
	 */
	@Authorized(value = { "Manage Flags", "Manage Global Properties" }, requireAll = true)
	public void savePatientFlagsProperties(PatientFlagsProperties properties);
	
	/**
	 * Returns the privileges that the Groovy evaluator should have when 
	 * executing a Groovy script
	 * 
	 * @return privileges the privileges allowed
	 */
	public Collection<Privilege> getPrivileges();

	/**
	 * Checks if given priority's name is duplicated
	 *
	 * @param priority object to verify uniqueness of priority name
	 * @return true or false depending on priority's name is duplicated or not
	 */
	@Authorized(value = { "Manage Flags" })
	boolean isPriorityNameDuplicated(Priority priority);

	/**
	 * Checks if given flag's name is duplicated
	 *
	 * @param flag object to verify uniqueness of flag name
	 * @return true or false depending on flag's name is duplicated or not
	 */
	@Authorized(value = { "Manage Flags" })
	boolean isFlagNameDuplicated(Flag flag);
	
	/**
	 * Gets a list of all Flags for the specified Patient
	 * 
	 * @param patient the patient
	 * @return the list of Flags for the Patient
	 */
	@Transactional(readOnly = true)
	public List<Flag> getFlagsForPatient(Patient patient);
	
	/**
	 * Gets a list of Flags that are triggers for the specified Patient, filtering the Flags by
	 * the specified filter
	 * 
	 * @param patient the patient
	 * @param filter the filter to filter the Flags by
	 * @return the list of Flags the Patient triggers
	 */
	@Transactional(readOnly = true)
	public List<Flag> getFlagsForPatient(Patient patient, Filter filter);
	
	/**
	 * Gets a list of Flags that are triggers for the specified Patient, filtered by Flags 
	 * Tagged for a specified location and role
	 * 
	 * @param patient the patient to test
	 * @param roles to filter tagged flags by
	 * @param displayPoint displayPoint to filter tagged flags by
	 * @return the list of Flags the Patient triggers
	 */
	@Transactional(readOnly = true)
	public List<Flag> getFlagsForPatient(Patient patient, Set<Role> roles, DisplayPoint displayPoint);
	
	/**
	 * Gets a list of Flags that are triggers for the specified Patient, filtered by Flags 
	 * Tagged for a specified location and role
	 * 
	 * (This method is identical to generateFlagsForPatient(Patient,Set<Role>,DisplayPoint) except that
	 * it takes a display point name as a string, instead of an actual DisplayPoint object)
	 * 
	 * @param patient the patient to test
	 * @param roles to filter tagged flags by
	 * @param displayPointName name of the displayPoint (as a String) to filter tagged flags by
	 * @return the list of Flags the Patient triggers
	 */
	@Transactional(readOnly = true)
	public List<Flag> getFlagsForPatient(Patient patient, Set<Role> roles, String displayPointName);
	
	/**
	 * Saves a Patient Flag in the Patient Flag table
	 * 
	 * @param patientFlag the patient flag to save
	 * @throws DAOException
	 */
	public void savePatientFlag(PatientFlag patientFlag) throws DAOException;
	
	/**
	 * Deletes all non voided flags for a given patient
	 * 
	 * @param patient the patient whose non voided flags to delete
	 * @throws DAOException
	 */
	public void deletePatientFlagsForPatient(Patient patient) throws DAOException;
	
	/**
	 * Deletes all patient flags for a given flag
	 * 
	 * @param flag the flag whose patient flags to delete
	 * @throws DAOException
	 */
	public void deletePatientFlagsForFlag(Flag flag) throws DAOException;
	
	/**
	 * Deletes a flag for a given patient
	 * 
	 * @param patient the patient whose flag to delete
	 * @param flag the flag to delete for the given patient
	 * @throws DAOException
	 */
	public void deletePatientFlagForPatient(Patient patient, Flag flag) throws DAOException;
	
	/**
	 * Evaluates all flags. It is an asynchronous operation.
	 * <p>
	 * There is no need to call this method in normal usage since flags are automatically
	 * re-evaluated whenever a flag or encounter is saved.
	 * <p>
	 *
	 * @return object representing the result of the started asynchronous operation
	 */
	public Future<?> evaluateAllFlags();
	
	/**
	 * Equivalent to deleting a patient flag
	 * 
	 * @param patientFlag PatientFlag to void
	 * @param reason String reason it's being voided
	 * @throws APIException
	 */
	@Authorized(PatientFlagsConstants.PRIV_MANAGE_PATIENT_FLAGS)
	public void voidPatientFlag(PatientFlag patientFlag, String reason) throws APIException;
	
	/**
	 * Revive a patient flag (pull a Lazarus)
	 * 
	 * @param patientFlag PatientFlag to unvoid
	 * @throws APIException
	 */
	@Authorized(PatientFlagsConstants.PRIV_MANAGE_PATIENT_FLAGS)
	public void unvoidPatientFlag(PatientFlag patientFlag) throws APIException;
	
	/**
	 * Gets a list of all PatientFlags for the specified Patient
	 * 
	 * @param patient the patient
	 * @return the list of PatientFlags for the Patient
	 */
	@Transactional(readOnly = true)
	public List<PatientFlag> getPatientFlags(Patient patient);
	
	/**
	 * Gets the voided PatientFlags for the specified Flag, that is the patient flags that were turned
	 * off.
	 * 
	 * @param flag the flag
	 * @return the list of voided PatientFlags for the Flag
	 */
	@Transactional(readOnly = true)
	@Authorized( { PatientFlagsConstants.PRIV_VIEW_PATIENT_FLAGS })
	public List<PatientFlag> getVoidedPatientFlags(Flag flag);
	
	/**
	 * Completely removes a PatientFlag from the database
	 * 
	 * @param patientFlag the patient flag to remove
	 */
	@Authorized(PatientFlagsConstants.PRIV_MANAGE_PATIENT_FLAGS)
	public void purgePatientFlag(PatientFlag patientFlag);
	
	@Transactional(readOnly = true)
	public List<PatientFlag> getPatientFlags(Patient patient, Set<Role> roles, String displayPointName);
}
