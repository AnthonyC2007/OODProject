package ie.ul.ood;

/**
 * the possible outcomes an exam board can give a student
 * at the end of a study period regarding their progression
 * 
 * PENDING the status has not yet been decided
 * PROGRESSING the student will progress as normal
 * PROGRESSING_WITH_COMPENSATION failed with D1 but QCA is high enough
 * REPEAT_MODULES failed one or more modules
 * REPEAT_YEAR failed too many modules or QCA is too low to compensate
 * ENROLLMENT_TERMINATED student is no longer a student
 * 
*/
public enum ProgressionStatus{
    PENDING, 
    PROGRESSING, 
    PROGRESSING_WITH_COMPENSATION, 
    REPEAT_MODULES, 
    REPEAT_YEAR, 
    ENROLLMENT_TERMINATED;
}