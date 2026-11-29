# Plan – Step 3 – JUnit tests (#13)

| | |
|---|---|
| **Issue** | #13 · branch `hotfix/junit-tests` |
| **Step** | Step 3 – JUnit tests (Pair 3) · issue #158 of the main repository |
| **Specification** | `ISO2-2026-Grupo3A102-Testing-P1.pdf` (Pair 2), statement ET.02.02 and table Q of the [README](../../README.md) |
| **Decisions** | D-001, D-004, D-005, D-008 |
| **Plan approved by** | David, 29/11/2026 |

## Questions and answers
None.

## Files
| File | Action | What |
|---|---|---|
| `src/test/java/es/uclm/iso2/parking/domain/ParkingStayTest.java` | create | TC-01 to TC-15, TC-51, TC-52 |
| `src/test/java/es/uclm/iso2/parking/domain/ParkingFeeCalculatorTest.java` | create | TC-16 to TC-31 |
| `src/test/java/es/uclm/iso2/parking/ui/ParkingConsoleTest.java` | create | TC-32 to TC-49 |
| `src/test/java/es/uclm/iso2/parking/ui/MainTest.java` | create | TC-50 |
| `pom.xml` | change | JaCoCo `haltOnFailure` to `true` |

## Steps
Tick each step with the hash of its commit (green `mvn -B verify`).
- [x] 1. Domain tests. `86f6807`
- [x] 2. Console and Main tests. `e9e1400`
- [x] 3. `haltOnFailure` to `true`. `509b33e`
- [x] 4. Wiki page *Test reports*. Wiki `349da8f`

## Verification
- [x] Every point of the issue is checked.
- [x] 52 test methods, one per case of the PDF.
- [x] `mvn -B verify` is green.

## Status
- **In progress:** nothing
- **Next step:** review and approval of the pull request to `develop`; after the merge, the final pull request `develop` → `main`
- **Open questions:** none
- **Last update:** 29/11/2026, David
