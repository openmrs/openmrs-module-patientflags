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
package org.openmrs.module.patientflags.task;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.openmrs.CohortMembership;
import org.openmrs.Patient;
import org.openmrs.api.context.Context;
import org.openmrs.api.context.Daemon;
import org.openmrs.module.DaemonToken;
import org.openmrs.module.patientflags.Flag;
import org.openmrs.module.patientflags.PatientFlag;
import org.openmrs.module.patientflags.PatientFlagsConstants;
import org.openmrs.module.patientflags.api.FlagService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PatientFlagTask implements Runnable {

	private static final Logger log = LoggerFactory.getLogger(PatientFlagTask.class);
	
	private static DaemonToken daemonToken;
	
	private Patient patient;
	
	private Flag flag;
	
	@Override
	public void run() {
		FlagService flagService = Context.getService(FlagService.class);
		
		if (patient != null) {
			log.debug("Generating patient flags for patient {}", patient.getUuid());
			generatePatientFlags(patient, flagService);
		}
		else if (flag != null) {
			log.debug("Generating patient flags for flag '{}'", flag.getName());
			generatePatientFlags(flag, flagService);
		}
		else {
			log.debug("Evaluating all patient flags");
			evaluateAllFlags();
		}
	}
	
	public static Runnable evaluateAllFlags() {
		return Daemon.runInDaemonThread(new AllFlagsEvaluator(), daemonToken);
	}

	public static void setDaemonToken(DaemonToken token) {
		daemonToken = token;
	}
	
	public void generatePatientFlags(Patient patient) {
		this.patient = patient;
		
		if (daemonToken != null) {
			Daemon.runInDaemonThread(this, daemonToken);
		}
	}
	
	public void generatePatientFlags(Flag flag) {
		this.flag = flag;
		
		if (daemonToken != null) {
			Daemon.runInDaemonThread(this, daemonToken);
		}
	}

	private static void generatePatientFlags(Flag flag, FlagService service) {

		service.deletePatientFlagsForFlag(flag);
		generatePatientFlagsForFlagAndPatient(flag,service);
	}

	private static void generatePatientFlagsForFlagAndPatient(Flag flag, FlagService service){
		if (!flag.getEnabled() || flag.getRetired()) {
			return;
		}
		
		HashMap<Object, Object> context = new HashMap<Object, Object>();
		org.openmrs.Cohort cohort = service.getFlaggedPatients(flag, context);
		if (cohort == null) {
			return;
		}

		Set<Integer> members = cohort.getMemberships()
				.stream()
				.map(CohortMembership::getPatientId)
				.collect(Collectors.toSet());

		// patient flags that users turned off (voided), by patient
		Map<Integer, List<PatientFlag>> turnedOff = service.getVoidedPatientFlags(flag)
				.stream()
				.collect(Collectors.groupingBy(patientFlag -> patientFlag.getPatient().getPatientId()));
		boolean keepTurnedOffFlagsOff = keepTurnedOffFlagsOff();

		// the flag no longer matches these patients: forget that they turned it off, so it shows if it matches again
		turnedOff.forEach((patientId, patientFlags) -> {
			if (!members.contains(patientId)) {
				patientFlags.forEach(service::purgePatientFlag);
			}
		});

		for (Integer patientId : members) {
			if (!handleTurnedOff(turnedOff.get(patientId), keepTurnedOffFlagsOff, service)) {
				continue;
			}

			@SuppressWarnings("unchecked")
			List<String> flgs = (List<String>)context.get(patientId);
			if (flgs != null) {
				for (String flg : flgs) {
					service.savePatientFlag(new PatientFlag(new Patient(patientId), flag, flg));
				}
			}
			else {
				service.savePatientFlag(new PatientFlag(new Patient(patientId), flag, flag.evalMessage(patientId)));
			}
		}
	}
	
	private void generatePatientFlags(Patient patient, FlagService service) {
		service.deletePatientFlagsForPatient(patient);
		
		HashMap<Object, Object> context = new HashMap<Object, Object>();
		List<Flag> flags = service.generateFlagsForPatient(patient, context);

		// patient flags that users turned off (voided), by flag
		Map<Integer, List<PatientFlag>> turnedOff = service.getPatientFlags(patient)
				.stream()
				.filter(PatientFlag::getVoided)
				.collect(Collectors.groupingBy(patientFlag -> patientFlag.getFlag().getFlagId()));
		boolean keepTurnedOffFlagsOff = keepTurnedOffFlagsOff();

		// enabled flags that no longer match the patient: forget that the patient's flag was turned off, so it
		// shows if it matches again (disabled and retired flags are not evaluated, so they are left alone)
		Set<Integer> matched = flags.stream().map(Flag::getFlagId).collect(Collectors.toSet());
		turnedOff.forEach((flagId, patientFlags) -> {
			Flag flag = patientFlags.get(0).getFlag();
			if (!matched.contains(flagId) && flag.getEnabled() && !flag.getRetired()) {
				patientFlags.forEach(service::purgePatientFlag);
			}
		});

		for (Flag flag : flags) {
			if (!handleTurnedOff(turnedOff.get(flag.getFlagId()), keepTurnedOffFlagsOff, service)) {
				continue;
			}

			@SuppressWarnings("unchecked")
			List<String> flgs = (List<String>)context.get(patient.getPatientId());
			if (flgs != null) {
				for (String flg : flgs) {
					service.savePatientFlag(new PatientFlag(patient, flag, flg));
				}
			}
			else {
				service.savePatientFlag(new PatientFlag(patient, flag, flag.evalMessage(patient.getPatientId())));
			}
		}
	}
	
	/**
	 * Handles the patient flags a user turned off for a patient and flag that still match.
	 * 
	 * @return true if the patient flag should be generated again
	 */
	private static boolean handleTurnedOff(List<PatientFlag> turnedOff, boolean keepTurnedOffFlagsOff,
			FlagService service) {
		if (turnedOff == null || turnedOff.isEmpty()) {
			return true;
		}
		if (keepTurnedOffFlagsOff) {
			return false;
		}
		// the flag comes back: remove the turned-off rows so the patient doesn't have it both off and on
		turnedOff.forEach(service::purgePatientFlag);
		return true;
	}
	
	private static boolean keepTurnedOffFlagsOff() {
		return Boolean.parseBoolean(Context.getAdministrationService()
				.getGlobalProperty(PatientFlagsConstants.GP_KEEP_TURNED_OFF_FLAGS_OFF, "false").trim());
	}
	
	//The only reason why we have this class is to be able to run in
	//a daemon thread in order to get daemon access to the database
	private static class AllFlagsEvaluator implements Runnable {

		@Override
		public void run() {
			FlagService flagService = Context.getService(FlagService.class);

			flagService.getAllFlags().forEach(flag -> Daemon.runInNewDaemonThread(new PatientFlagGenerator(flag)));
		}
	}

	private static class PatientFlagGenerator implements  Runnable {
		private final Flag flag;

		PatientFlagGenerator(Flag flag){
			this.flag = flag;
		}

        @Override
        public void run() {
            FlagService service = Context.getService(FlagService.class);
            generatePatientFlagsForFlagAndPatient(flag, service);
        }
    }
}
