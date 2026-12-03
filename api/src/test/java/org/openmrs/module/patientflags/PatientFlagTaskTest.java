package org.openmrs.module.patientflags;

import org.junit.Before;
import org.junit.Test;
import org.openmrs.GlobalProperty;
import org.openmrs.Patient;
import org.openmrs.api.PatientService;
import org.openmrs.api.context.Context;
import org.openmrs.module.DaemonToken;
import org.openmrs.module.Module;
import org.openmrs.module.ModuleFactory;
import org.openmrs.module.patientflags.api.FlagService;
import org.openmrs.module.patientflags.task.PatientFlagTask;
import org.openmrs.test.BaseModuleContextSensitiveTest;

import java.lang.reflect.Method;
import java.util.List;

import static junit.framework.TestCase.assertFalse;
import static junit.framework.TestCase.assertTrue;
import static org.junit.Assert.assertEquals;

public class PatientFlagTaskTest extends BaseModuleContextSensitiveTest {

    protected static final String XML_DATASET_PATH = "org/openmrs/module/patientflags/include/";

    private static final String TEST_DATASET_FILE = XML_DATASET_PATH + "patientflagtest-dataset.xml";

    PatientFlagTask patientFlagTask;

    @Before
    public void initTestData() throws Exception {
        initializeInMemoryDatabase();
        executeDataSet(TEST_DATASET_FILE);
        patientFlagTask = new PatientFlagTask();
        PatientFlagTask.setDaemonToken(new DaemonToken("daemon token"));

        authenticate();

        Module flagModule = new Module("flag module");
        flagModule.setModuleId("flag module");
        flagModule.setModuleActivator(new PatientFlagsModuleActivator());

        Method passDaemonTokenMethod = ModuleFactory.class.getDeclaredMethod("passDaemonToken", Module.class);
        passDaemonTokenMethod.setAccessible(true);
        passDaemonTokenMethod.invoke(null, flagModule);

        Method getDaemonTokenMethod = ModuleFactory.class.getDeclaredMethod("getDaemonToken", Module.class);
        getDaemonTokenMethod.setAccessible(true);
        DaemonToken token = (DaemonToken)getDaemonTokenMethod.invoke(null, flagModule);

        PatientFlagTask.setDaemonToken(token);
    }
 
    @Test
    public void generatePatientFlags_shouldGeneratePatientFlagsForPatient() {
        Patient patient = Context.getService(PatientService.class).getPatient(1);
        patientFlagTask.generatePatientFlags(patient);
        List<PatientFlag> patientFlags = Context.getService(FlagService.class).getPatientFlags(patient);
        assertFalse(patientFlags.isEmpty());
    }

    @Test
    public void generatePatientFlags_shouldGeneratePatientFlagsForFlag() {
        Patient patient = Context.getService(PatientService.class).getPatient(1);
        Flag flag = Context.getService(FlagService.class).getFlag(1);
        patientFlagTask.generatePatientFlags(flag);
        List<PatientFlag> patientFlags = Context.getService(FlagService.class).getPatientFlags(patient);
        assertFalse(patientFlags.isEmpty());
    }

    @Test
    public void evaluateAllFlags_shouldEvaluateAllFlagsAndAllPatients() {
        Patient patient = Context.getService(PatientService.class).getPatient(1);
        patientFlagTask.run();
        List<PatientFlag> patientFlags = Context.getService(FlagService.class).getPatientFlags(patient);
        assertFalse(patientFlags.isEmpty());
    }

    // patient 2 still matches DRUG FLAG (flag 1), but has turned that patient flag off (voided)

    @Test
    public void generatePatientFlags_shouldBringBackATurnedOffFlagWithoutADuplicateByDefault() {
        Patient patient = Context.getService(PatientService.class).getPatient(2);

        runSynchronously(task -> task.generatePatientFlags(patient));

        assertOnlyPatientFlag(patient, 1, false);
    }

    @Test
    public void generatePatientFlags_shouldKeepATurnedOffFlagOffWhenConfigured() {
        keepTurnedOffFlagsOff();
        Patient patient = Context.getService(PatientService.class).getPatient(2);

        runSynchronously(task -> task.generatePatientFlags(patient));

        assertOnlyPatientFlag(patient, 1, true);
    }

    @Test
    public void generatePatientFlagsForFlag_shouldBringBackATurnedOffFlagWithoutADuplicateByDefault() {
        Patient patient = Context.getService(PatientService.class).getPatient(2);
        Flag flag = Context.getService(FlagService.class).getFlag(1);

        runSynchronously(task -> task.generatePatientFlags(flag));

        assertOnlyPatientFlag(patient, 1, false);
    }

    @Test
    public void generatePatientFlagsForFlag_shouldKeepATurnedOffFlagOffWhenConfigured() {
        keepTurnedOffFlagsOff();
        Patient patient = Context.getService(PatientService.class).getPatient(2);
        Flag flag = Context.getService(FlagService.class).getFlag(1);

        runSynchronously(task -> task.generatePatientFlags(flag));

        assertOnlyPatientFlag(patient, 1, true);
        // patient 1 no longer matches DRUG FLAG: its stale active row is removed, so regeneration ran
        Patient otherPatient = Context.getService(PatientService.class).getPatient(1);
        assertFalse(hasActivePatientFlag(otherPatient, 1));
    }

    // patient 2 does not match FOOD FLAG (flag 2)

    @Test
    public void generatePatientFlags_shouldForgetATurnedOffFlagThatNoLongerMatches() {
        keepTurnedOffFlagsOff();
        Patient patient = Context.getService(PatientService.class).getPatient(2);
        turnOff(patient, 2);

        runSynchronously(task -> task.generatePatientFlags(patient));

        assertNoPatientFlag(patient, 2);
        assertOnlyPatientFlag(patient, 1, true);
    }

    @Test
    public void generatePatientFlagsForFlag_shouldForgetATurnedOffFlagThatNoLongerMatches() {
        keepTurnedOffFlagsOff();
        Patient patient = Context.getService(PatientService.class).getPatient(2);
        turnOff(patient, 2);
        Flag flag = Context.getService(FlagService.class).getFlag(2);

        runSynchronously(task -> task.generatePatientFlags(flag));

        assertNoPatientFlag(patient, 2);
    }

    // disabled and retired flags are not evaluated, so a turned-off patient flag of one is left alone

    @Test
    public void generatePatientFlags_shouldKeepATurnedOffPatientFlagOfADisabledFlag() {
        keepTurnedOffFlagsOff();
        Patient patient = Context.getService(PatientService.class).getPatient(2);
        FlagService flagService = Context.getService(FlagService.class);
        Flag flag = flagService.getFlag(1);
        flag.setEnabled(false);
        flagService.saveFlag(flag);

        runSynchronously(task -> task.generatePatientFlags(patient));

        assertOnlyPatientFlag(patient, 1, true);
    }

    @Test
    public void generatePatientFlags_shouldKeepATurnedOffPatientFlagOfARetiredFlag() {
        keepTurnedOffFlagsOff();
        Patient patient = Context.getService(PatientService.class).getPatient(2);
        turnOff(patient, 2);
        FlagService flagService = Context.getService(FlagService.class);
        Flag flag = flagService.getFlag(2);
        flag.setRetired(true);
        flag.setRetiredBy(Context.getAuthenticatedUser());
        flag.setDateRetired(new java.util.Date());
        flag.setRetireReason("test");
        flagService.saveFlag(flag);

        runSynchronously(task -> task.generatePatientFlags(patient));

        assertOnlyPatientFlag(patient, 2, true);
    }

    // "Evaluate all flags" deletes the patient flags, then generates every flag again

    @Test
    public void evaluateAllFlags_shouldDeleteActivePatientFlagsButKeepTurnedOffOnes() {
        Patient patient = Context.getService(PatientService.class).getPatient(2);
        Patient otherPatient = Context.getService(PatientService.class).getPatient(1);

        Context.getService(FlagService.class).evaluateAllFlags();

        assertOnlyPatientFlag(patient, 1, true);
        assertNoPatientFlag(otherPatient, 1);
    }

    @Test
    public void evaluateAllFlags_shouldKeepATurnedOffFlagOffWhenConfigured() {
        keepTurnedOffFlagsOff();
        Patient patient = Context.getService(PatientService.class).getPatient(2);
        FlagService flagService = Context.getService(FlagService.class);

        flagService.evaluateAllFlags();
        // the evaluator generates each flag in a daemon thread, outside this test's transaction: do it here instead
        for (Flag flag : flagService.getAllFlags()) {
            runSynchronously(task -> task.generatePatientFlags(flag));
        }

        assertOnlyPatientFlag(patient, 1, true);
    }

    @Test
    public void generatePatientFlags_shouldStillGenerateFlagsThatWereNotVoided() {
        // patient 1 matches FOOD FLAG (flag 2) and has never turned it off
        Patient patient = Context.getService(PatientService.class).getPatient(1);

        runSynchronously(task -> task.generatePatientFlags(patient));

        assertTrue(hasActivePatientFlag(patient, 2));
    }

    /**
     * Without a daemon token the task only records what to generate, so run() can be called on the
     * test thread, inside the test transaction.
     */
    private void runSynchronously(java.util.function.Consumer<PatientFlagTask> setUp) {
        PatientFlagTask.setDaemonToken(null);
        // saveFlag reloads the service's flag cache from this transaction; background threads started by
        // other tests can otherwise leave it loaded from a database without the test data
        FlagService flagService = Context.getService(FlagService.class);
        flagService.saveFlag(flagService.getFlag(1));
        PatientFlagTask task = new PatientFlagTask();
        setUp.accept(task);
        task.run();
    }

    private boolean hasActivePatientFlag(Patient patient, int flagId) {
        return Context.getService(FlagService.class).getPatientFlags(patient).stream()
                .anyMatch(pf -> !pf.getVoided() && pf.getFlag().getFlagId().equals(flagId));
    }

    private void keepTurnedOffFlagsOff() {
        Context.getAdministrationService().saveGlobalProperty(
                new GlobalProperty(PatientFlagsConstants.GP_KEEP_TURNED_OFF_FLAGS_OFF, "true"));
    }

    private void turnOff(Patient patient, int flagId) {
        FlagService flagService = Context.getService(FlagService.class);
        PatientFlag patientFlag = new PatientFlag(patient, flagService.getFlag(flagId), "Test");
        patientFlag.setVoided(true);
        patientFlag.setVoidedBy(Context.getAuthenticatedUser());
        patientFlag.setDateVoided(new java.util.Date());
        patientFlag.setVoidReason("turned off");
        flagService.savePatientFlag(patientFlag);
    }

    private void assertNoPatientFlag(Patient patient, int flagId) {
        assertFalse(Context.getService(FlagService.class).getPatientFlags(patient).stream()
                .anyMatch(pf -> pf.getFlag().getFlagId().equals(flagId)));
    }

    private void assertOnlyPatientFlag(Patient patient, int flagId, boolean voided) {
        List<PatientFlag> patientFlags = Context.getService(FlagService.class).getPatientFlags(patient).stream()
                .filter(pf -> pf.getFlag().getFlagId().equals(flagId))
                .collect(java.util.stream.Collectors.toList());
        assertEquals(1, patientFlags.size());
        assertEquals(voided, patientFlags.get(0).getVoided());
    }
}
