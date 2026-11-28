# TW.02.01 – Test design of Problem 1 (Parking) – Step 2 – Pair 2 (Adam Gouram El Bouhali, Javier Villanueva Crespo)

**Baseline.** ET.02.02; [frozen source and README Q1–Q5](https://github.com/MarcosLorCar/ISO2-2026-Grupo3A102-Testing-P1/tree/29042af); [P1 issue 12](https://github.com/MarcosLorCar/ISO2-2026-Grupo3A102-Testing-P1/issues/12); [group issue 157](https://github.com/igrt08-uclm/2026-ISO2-3A1.02/issues/157). Amounts in the domain are whole euro cents. Each TC identifies one test method for Pair 3.

## 1. Pseudocode

```text
ParkingStay(entry, exit)
    if entry is null OR exit is null: throw the null-date exception
    if exit is not strictly after entry: throw the ordering exception
    store entry and exit

ParkingStay.totalMinutesRoundedUp()
    elapsed = duration between entry and exit
    s = elapsed.wholeSeconds
    if elapsed.nanosecondPart > 0: increment s
    return integer quotient (s + 59) / 60

ParkingStay.calculateFeeCents()
    return ParkingFeeCalculator.calculateFeeCents(totalMinutesRoundedUp())

ParkingFeeCalculator.calculateFeeCents(totalMinutes)
    if totalMinutes <= 30: return 0
    billable = totalMinutes - 30
    blocks = integer quotient billable / 1440
    remainderFee = (billable modulo 1440) * 5
    if remainderFee > 2000: set remainderFee to 2000
    return blocks * 2000 + remainderFee
```

The free allowance applies once. In the frozen implementation the first cap is reached at 30 + 2000/5 = 430 total minutes. The next block first adds money at 30 + 1440 + 1 = 1471 minutes. See the open Q1 interpretation below.

## 2. Test units

| Case-table name | Unit under test | Observation |
|---|---|---|
| Stay constructor | `ParkingStay(LocalDateTime entry, LocalDateTime exit)` | Construct or catch the exception. On success check `getEntry()` and `getExit()`. |
| Stay fee | `ParkingStay.calculateFeeCents()` | Exercise private `totalMinutesRoundedUp()` through the public fee. |
| Minutes fee | `ParkingFeeCalculator.calculateFeeCents(long totalMinutes)` | Call directly with an already rounded duration. |
| Console constructor | `ParkingConsole(InputStream in, PrintStream out)` | Supply fresh in-memory streams where marked present. |
| Parse / Format | `ParkingConsole.parseDateTime(String input)` / `ParkingConsole.formatEuros(long cents)` | Inspect the returned timestamp, exact text or exception. |
| Run | `ParkingConsole.run()` | Supply scripted lines and capture output; this exercises private `readDateTime(String label)` at both prompts. |
| Main | `Main.main(String[] args)` | Call once with redirected standard streams. |

## 3. Variables

| Method | Input or state read | Output, exception or changed state |
|---|---|---|
| Stay constructor | Two nullable local timestamps | Stores both timestamps or throws IllegalArgumentException before construction completes. |
| Getters | Stored entry or exit | Corresponding LocalDateTime. |
| Rounded duration / stay fee | Stored, strictly ordered timestamps | The helper returns positive whole minutes; the public method returns cents as long. |
| Minutes fee | Nonnegative long; derived billable minutes, full blocks and remainder | long cents. Zero is valid at this interface although equal timestamps fail construction. |
| Console constructor | Two stream references | Initializes scanner and output or throws IllegalArgumentException. |
| Parse | Raw nullable string | LocalDateTime, IllegalArgumentException for missing text, or DateTimeParseException for malformed text. |
| Format | long cents | Euro string or IllegalArgumentException for a negative amount. |
| Read / Run | Prompt label, successive lines or end-of-file | Read returns a timestamp or null on termination; invalid lines trigger a printed error and retry. Run returns void, prints fees or errors and consumes input. |
| Main | Argument array (unused), standard streams | Returns void after the console terminates. |

## 4. Test values per variable

**Equivalence** selects a representative of a class. **Limit Val.** tests at or beside a boundary. **Conjeture** denotes error guessing. Classes partition inputs within each unit; a class may have several selected values. For combinations, section 5 counts those selected levels. Constants themselves are fixed.

| Method | Parameter | Equivalence classes | Testing values |
|---|---|---|---|
| Stay constructor | entry | Absent; present | **Conjeture** null; **Equivalence** E. |
| Stay constructor | exit | Absent; one tick before, at, or one tick after reference E | **Conjeture** null; **Limit Val.** E − 1 ns, E, E + 1 ns. E is a fixed timestamp even when entry is null. |
| Stay fee | Base duration | End of free period; first cap; end of first billable block | **Limit Val.** 30, 430, 1470 whole minutes. |
| Stay fee | Extra duration | Exact minute; extra whole second; fractional second | **Limit Val.** 0, 1 s, 1 ns. |
| Stay fee | Entry calendar context | Ordinary midnight; month boundary; leap-day transition | **Conjeture** 23:55 on 10 Nov 2026, 30 Apr 2026, 28 Feb 2028. Exit is derived from entry and duration. |
| Minutes fee | totalMinutes | Free; uncapped charge; first cap and plateau; completed blocks and remainder | **Limit Val.** 0, 1, 29, 30, 31, 429, 430, 431, 1439, 1440, 1441, 1469, 1470, 1471. **Equivalence** 4350 (three full billable blocks). **Conjeture** 2880000030 (two million blocks; result exceeds signed 32-bit range). |
| Console constructor | in; out | Present or null for each | **Equivalence** working input and output; **Conjeture** either or both null. |
| Parse | input | Null; blank after trimming; malformed; minute precision; seconds precision | **Conjeture** null, bad; **Equivalence** spaces, minute timestamp, padded timestamp with seconds. |
| Format | cents | Negative; zero; positive below one euro; whole euro | **Limit Val.** −1, 0, 99, 100; **Equivalence** 5 (zero-padding). |
| Run | Input transcript | Entry EOF; entry command; exit EOF; recovery followed by exit command | **Equivalence** TC-46–48; **Conjeture** TC-49 exercises repeated bad input, chronological error and a successful retry. |
| Main | args / stdin | Ignored arguments; terminating input | **Equivalence** empty array, one exit line. |

## 5. Maximum number of test cases

T.04 slide 42 takes the product of the numbers of selected values of independent factors for one invocation. These maxima describe the finite model in section 4. Sum across methods because each case has one primary unit. For the stay constructor, two null-entry calls with exits E ± 1 ns are feasible and have the same exception as the null-entry call with exit E. Different input tuples still count separately. For the parameterless stay fee, the three factors construct its receiver: choose entry context, whole minutes and extra duration, then derive exit. The getters and private helpers are observed within their calling cases.

| Primary method | Factors and number of selected values | Maximum |
|---|---|---:|
| ParkingStay constructor | entry (2) × exit (4) | 8 |
| ParkingStay.calculateFeeCents() | calendar (3) × base minutes (3) × extra duration (3) | 27 |
| ParkingFeeCalculator.calculateFeeCents(long) | totalMinutes (16) | 16 |
| ParkingConsole constructor | in (2) × out (2) | 4 |
| ParkingConsole.parseDateTime | input (5) | 5 |
| ParkingConsole.formatEuros | cents (5) | 5 |
| ParkingConsole.run | input transcript (4); captured output is an observation | 4 |
| Main.main | terminating stdin script (1); unused args fixed to an empty array | 1 |
| **Total** | **8 + 27 + 16 + 4 + 5 + 5 + 4 + 1** | **70** |

## 6. Each use

T.04 slides 39 and 43 require every selected value of every factor at least once. The widest factor supplies a lower bound. In these unconstrained models the suites below attain that bound. For a single factor, each distinct value needs its own case. In particular, selecting 16 minute values for boundary analysis also commits the each-use suite to all 16.

| Primary method | Minimum | Each-use suite (TC numbers; inputs in the catalogue) |
|---|---:|---|
| ParkingStay constructor | max(2,4) = 4 | 02, 03, 04, 06 (exits E, null, E − 1 ns, E + 1 ns; both entry levels) |
| ParkingStay.calculateFeeCents() | max(3,3,3) = 3 | 07, 12, 14 (one of every base, extra and calendar) |
| ParkingFeeCalculator.calculateFeeCents(long) | 16 | 16–31 |
| ParkingConsole constructor | max(2,2) = 2 | 32, 33 (both present; both null) |
| ParkingConsole.parseDateTime | 5 | 36–40 |
| ParkingConsole.formatEuros | 5 | 41–45 |
| ParkingConsole.run | 4 | 46–49 |
| Main.main | 1 | 50 |
| **Total** | **40** | **4 + 3 + 16 + 2 + 5 + 5 + 4 + 1** |

## 7. Pairwise

T.04 *Testing Management* (English v1.15), slide **39**, defines pair coverage; slide **44**, section T.04.05, describes **AETG (Automatic Efficient Test Generator)** and randomized ordering of the remaining parameters. We used this AETG-style greedy construction: start with all cross-factor value pairs uncovered. For each new row, build 50 candidate rows using shuffled parameter orders (seed 157). Choose the first value by uncovered-pair incidence, then the values that cover the most uncovered pairs with values already chosen; break ties randomly. Keep the candidate covering the most new pairs, mark these visited and repeat. The candidate count and seed are reproducibility choices for this design.

| Primary method | AETG suite (TC numbers) | Each use ≤ AETG ≤ maximum | PICT rows | Distinct value pairs covered by each generator |
|---|---|---:|---:|---:|
| ParkingStay constructor | 01–06, 51, 52 | 4 ≤ 8 ≤ 8 | 8 | 8/8 |
| ParkingStay.calculateFeeCents() | 07–15 | 3 ≤ 9 ≤ 27 | 9 | 27/27 |
| ParkingConsole constructor | 32–35 | 2 ≤ 4 ≤ 4 | 4 | 4/4 |

For two factors every pair is a complete row. For the stay fee there are nine possible base/extra pairs; the same nine rows also cover all nine base/calendar and nine extra/calendar pairs. The annex gives the model and actual PICT output for each method. Set comparison of the two-column projections verifies coverage independent of output order. The three AETG suites contain **21 cases** in total. The other methods have one varying factor each and no cross-factor pairs.

## 8. Decision coverage

Each witness reaches the stated decision. T and F denote the result of the full source predicate. The two constant loops in the console have only a true outcome; TC-49 repeats both, and TC-46–49 cover their explicit exits. TC-49 also exercises both exception handlers, including the two parse-error types in the multi-catch.

| ID | Source decision | True witness | False witness |
|---|---|---|---|
| D1 | Stay: either timestamp null | TC-02 | TC-06 |
| D2 | Stay: exit not strictly after entry | TC-04, TC-05 | TC-06 |
| D3 | Rounding: duration nanosecond part > 0 | TC-13 | TC-08 |
| D4 | Minutes fee: totalMinutes ≤ 30 | TC-19 | TC-20 |
| D5 | Minutes fee: remainder fee > 2000 | TC-23 | TC-22 |
| D6 | Console: either stream null | TC-35 | TC-32 |
| D7 | Parse: input null or trimmed text empty | TC-36, TC-37 | TC-39 |
| D8 | Format: cents < 0 | TC-41 | TC-42 |
| D9 | Run: entry read returned null | TC-46 | TC-48 |
| D10 | Run: exit read returned null | TC-48 | TC-49 (first stay) |
| D11 | Read: scanner has no next line | TC-46 | TC-47 |
| D12 | Read: trimmed line equals exit, ignoring case | TC-47 | TC-49 (date line) |

## 9. MC/DC coverage

For each OR, A is the left operand and B the right operand. Both baseline conditions are false. Each witness changes the result from false to true. Java skips B when A is true. For dates and streams B still has a known input-derived value; the table records that value even where Java skips evaluation.

| Decision | Independent condition | False case (A,B → result) | True case (A,B → result) | Other condition |
|---|---|---|---|---|
| D1 | A: entry null | TC-06 (F,F → F) | TC-02 (T,F → T) | Exit present in both |
| D1 | B: exit null | TC-06 (F,F → F) | TC-03 (F,T → T) | Entry present in both |
| D6 | A: input stream null | TC-32 (F,F → F) | TC-35 (T,F → T) | Output present in both |
| D6 | B: output stream null | TC-32 (F,F → F) | TC-34 (F,T → T) | Input present in both |
| D7 | A: text null | TC-39 (F,F → F) | TC-36 (T,– → T) | Masking witness: B cannot be evaluated on null |
| D7 | B: trimmed text empty | TC-39 (F,F → F) | TC-37 (F,T → T) | Text present in both |

A strict unique-cause pair with an observable, fixed Boolean value of B is infeasible for D7-A: invoking trim on null has no Boolean result. The masking pair exercises the actual short-circuit semantics. Each remaining decision has one condition; its true/false witnesses are in section 8.

## 10. Comments

The 52 distinct cases cover all 39 modeled pair obligations and target both outcomes of all 12 data-dependent decisions. Nine cases form the compound-condition witness set (TC-02, 03, 06, 32, 34, 35, 36, 37, 39). The first-cap cases distinguish reaching €20.00 from executing the clamp; both produce the same amount. The nanosecond case immediately above 30 minutes distinguishes truncation from the specified rounding even though most fractional durations would leave the same fee.

The final catalogue is the union of the suites. Membership counts overlap. The last column assigns each case once, in the displayed order; a zero means earlier suites already contain all the witnesses. Decision and MC/DC labels identify the selected witnesses in sections 8 and 9.

| Suite or technique | Member cases | Newly added to union |
|---|---:|---:|
| Each use | 40 | 40 |
| Pairwise | 21 | 12 |
| Limit Val. | 30 | 0 |
| Conjeture | 21 | 0 |
| Decision | 21 | 0 |
| MC/DC | 9 | 0 |
| **Union** | **52 distinct** | **52** |

The expected observations for all 52 catalogue rows were checked against the frozen Java source at 29042af on JDK 21, including exception messages, returned fees and console transcripts. This is design coverage. Pair 3 measures the required **80% bundle line coverage** during Step 3 (D-004, D-008). The finite suite samples dates, durations and input histories; it does not exhaust three-way interactions, every timestamp, or all library parser failures. Private utility constructors have no public use path.

## Not defined / questions for Pair 1

- **Q1 block origin, awaiting Pair 1.** At 24 h + 1 min the frozen implementation returns 2000 cents (€20.00): it subtracts the free 30 minutes before forming 1440-minute blocks. Counting blocks from entry would give 2005 cents (€20.05). Cases sensitive to this interpretation, and nearby reference cases, carry the label **behaviour of develop**. Pair 2 will revisit those expectations if Pair 1 clarifies Q1.
- **Negative totalMinutes.** The public calculator documents nonnegative input. A negative argument is outside that contract. Pair 3 has no required expected result for it. The negative-cent formatting case has a separate, explicit exception contract.

## Test cases

**Notation.** E = 2026-11-28T12:00. For stay-fee cases, build the exit by adding the stated duration to the supplied entry using LocalDateTime. For Run, each slash separates input lines; EOF closes the stream without a further line. A = `2026-11-28 12:00`, B = `2026-11-28 12:31`, blank = an empty line. TC-47 uses the literal line `  eXiT  `. Use UTF-8 streams. Listed output fragments occur in order; prompts end in a space and use print, while banner, result, error and farewell use println.

| Transcript symbol | Exact text |
|---|---|
| Banner | `Parking Fee Calculator (type 'exit' at any prompt to quit)` |
| entry prompt | `Enter entry date/time (yyyy-MM-dd HH:mm[:ss]) or 'exit' to quit: ` |
| exit prompt | `Enter exit date/time (yyyy-MM-dd HH:mm[:ss]) or 'exit' to quit: ` |
| F | `Error: invalid date/time format. Expected yyyy-MM-dd HH:mm or yyyy-MM-dd HH:mm:ss.` |
| O | `Error: Exit date/time must be strictly after entry date/time.` |

In an exception cell, the text before the first colon is the exception type and the remainder is its exact message. The malformed-literal message comes from the Java date/time parser. Formatting cases use quotation marks to delimit the returned string.

| ID | Method | Input (and precondition) | Expected result | Postcondition | Technique |
|---|---|---|---|---|---|
| TC-01 | Stay constructor | null, null | IllegalArgumentException: Entry and exit date/times cannot be null. | Construction fails | Pairwise; Conjeture |
| TC-02 | Stay constructor | null, E | IllegalArgumentException: Entry and exit date/times cannot be null. | Construction fails | Each use; Pairwise; Conjeture; Decision; MC/DC |
| TC-03 | Stay constructor | E, null | IllegalArgumentException: Entry and exit date/times cannot be null. | Construction fails | Each use; Pairwise; Conjeture; MC/DC |
| TC-04 | Stay constructor | E, E − 1 ns | IllegalArgumentException: Exit date/time must be strictly after entry date/time. | Construction fails | Each use; Pairwise; Limit Val.; Decision |
| TC-05 | Stay constructor | E, E | IllegalArgumentException: Exit date/time must be strictly after entry date/time. | Construction fails | Pairwise; Limit Val.; Decision |
| TC-06 | Stay constructor | E, E + 1 ns | Object created; fee 0 cents (€0.00) | Both getters equal their supplied timestamps | Each use; Pairwise; Limit Val.; Decision; MC/DC |
| TC-07 | Stay fee | 2026-11-10T23:55; exit = entry + 1470 min + 1 s | 2,005 cents (€20.05) · behaviour of develop | Timestamps retained | Each use; Pairwise; Limit Val.; Conjeture |
| TC-08 | Stay fee | 2026-04-30T23:55; exit = entry + 30 min + 1 s | 5 cents (€0.05) | Timestamps retained | Pairwise; Limit Val.; Conjeture; Decision |
| TC-09 | Stay fee | 2028-02-28T23:55; exit = entry + 430 min + 1 s | 2,000 cents (€20.00) | Timestamps retained | Pairwise; Limit Val.; Conjeture |
| TC-10 | Stay fee | 2026-11-10T23:55; exit = entry + 430 min | 2,000 cents (€20.00) | Timestamps retained | Pairwise; Limit Val.; Conjeture |
| TC-11 | Stay fee | 2026-04-30T23:55; exit = entry + 1470 min | 2,000 cents (€20.00) · behaviour of develop | Timestamps retained | Pairwise; Limit Val.; Conjeture |
| TC-12 | Stay fee | 2028-02-28T23:55; exit = entry + 30 min | 0 cents (€0.00) | Timestamps retained | Each use; Pairwise; Limit Val.; Conjeture |
| TC-13 | Stay fee | 2026-11-10T23:55; exit = entry + 30 min + 1 ns | 5 cents (€0.05) | Timestamps retained | Pairwise; Limit Val.; Conjeture; Decision |
| TC-14 | Stay fee | 2026-04-30T23:55; exit = entry + 430 min + 1 ns | 2,000 cents (€20.00) | Timestamps retained | Each use; Pairwise; Limit Val.; Conjeture |
| TC-15 | Stay fee | 2028-02-28T23:55; exit = entry + 1470 min + 1 ns | 2,005 cents (€20.05) · behaviour of develop | Timestamps retained | Pairwise; Limit Val.; Conjeture |
| TC-16 | Minutes fee | 0 | 0 cents (€0.00) | Returns a long | Each use; Limit Val. |
| TC-17 | Minutes fee | 1 | 0 cents (€0.00) | Returns a long | Each use; Limit Val. |
| TC-18 | Minutes fee | 29 | 0 cents (€0.00) | Returns a long | Each use; Limit Val. |
| TC-19 | Minutes fee | 30 | 0 cents (€0.00) | Returns a long | Each use; Limit Val.; Decision |
| TC-20 | Minutes fee | 31 | 5 cents (€0.05) | Returns a long | Each use; Limit Val.; Decision |
| TC-21 | Minutes fee | 429 | 1,995 cents (€19.95) | Returns a long | Each use; Limit Val. |
| TC-22 | Minutes fee | 430 | 2,000 cents (€20.00) | Returns a long | Each use; Limit Val.; Decision |
| TC-23 | Minutes fee | 431 | 2,000 cents (€20.00) | Returns a long | Each use; Limit Val.; Decision |
| TC-24 | Minutes fee | 1439 | 2,000 cents (€20.00) · behaviour of develop | Returns a long | Each use; Limit Val. |
| TC-25 | Minutes fee | 1440 | 2,000 cents (€20.00) · behaviour of develop | Returns a long | Each use; Limit Val. |
| TC-26 | Minutes fee | 1441 | 2,000 cents (€20.00) · behaviour of develop | Returns a long | Each use; Limit Val. |
| TC-27 | Minutes fee | 1469 | 2,000 cents (€20.00) · behaviour of develop | Returns a long | Each use; Limit Val. |
| TC-28 | Minutes fee | 1470 | 2,000 cents (€20.00) · behaviour of develop | Returns a long | Each use; Limit Val. |
| TC-29 | Minutes fee | 1471 | 2,005 cents (€20.05) · behaviour of develop | Returns a long | Each use; Limit Val. |
| TC-30 | Minutes fee | 4350 | 6,000 cents (€60.00) · behaviour of develop | Returns a long | Each use; Equivalence |
| TC-31 | Minutes fee | 2880000030 | 4,000,000,000 cents (€40,000,000.00) · behaviour of develop | Returns a long | Each use; Conjeture |
| TC-32 | Console constructor | Present, Present | Object created | Ready to read from injected stream | Each use; Pairwise; Decision; MC/DC; Equivalence |
| TC-33 | Console constructor | Null, Null | IllegalArgumentException: Input and output streams cannot be null. | Construction fails | Each use; Pairwise; Conjeture; Equivalence |
| TC-34 | Console constructor | Present, Null | IllegalArgumentException: Input and output streams cannot be null. | Construction fails | Pairwise; Conjeture; MC/DC; Equivalence |
| TC-35 | Console constructor | Null, Present | IllegalArgumentException: Input and output streams cannot be null. | Construction fails | Pairwise; Conjeture; Decision; MC/DC; Equivalence |
| TC-36 | Parse | null | IllegalArgumentException: Date/time input cannot be null or blank. | No timestamp returned | Each use; Conjeture; Decision; MC/DC |
| TC-37 | Parse | three ASCII spaces | IllegalArgumentException: Date/time input cannot be null or blank. | No timestamp returned | Each use; Decision; MC/DC; Equivalence |
| TC-38 | Parse | bad | DateTimeParseException: Text 'bad' could not be parsed at index 0 | No timestamp returned | Each use; Conjeture |
| TC-39 | Parse | 2026-11-28 12:00 | 2026-11-28T12:00:00 | Returns the stated LocalDateTime | Each use; Decision; MC/DC; Equivalence |
| TC-40 | Parse | two spaces + 2026-11-28 12:00:59 + two spaces | 2026-11-28T12:00:59 | Returns the stated LocalDateTime | Each use; Equivalence |
| TC-41 | Format | -1 | IllegalArgumentException: Fee in cents cannot be negative. | No string returned | Each use; Limit Val.; Decision |
| TC-42 | Format | 0 | “€0.00” | Returns the exact string | Each use; Limit Val.; Decision |
| TC-43 | Format | 5 | “€0.05” | Returns the exact string | Each use; Equivalence |
| TC-44 | Format | 99 | “€0.99” | Returns the exact string | Each use; Limit Val. |
| TC-45 | Format | 100 | “€1.00” | Returns the exact string | Each use; Limit Val. |
| TC-46 | Run | EOF | Banner, entry prompt, Goodbye. | Returns after printing Goodbye. once | Each use; Decision; Equivalence; Control flow |
| TC-47 | Run | Spaced mixed-case exit command at entry | Banner, entry prompt, Goodbye. | Returns after printing Goodbye. once | Each use; Decision; Equivalence; Control flow |
| TC-48 | Run | A / EOF | Banner, entry prompt, exit prompt, Goodbye. | Returns after printing Goodbye. once | Each use; Decision; Equivalence; Control flow |
| TC-49 | Run | blank / bad / A / A / A / B / A / eXiT | Banner, entry prompt, F, entry prompt, F, entry prompt, exit prompt, O, entry prompt, exit prompt, Total parking fee: €0.05, entry prompt, exit prompt, Goodbye. | Returns after printing Goodbye. once | Each use; Conjeture; Decision; Control flow |
| TC-50 | Main | Empty argument array; standard input contains exit followed by newline | Banner, entry prompt, Goodbye. | Returns; restore original standard streams in test cleanup | Each use; Equivalence; Entry point |
| TC-51 | Stay constructor | null, E − 1 ns | IllegalArgumentException: Entry and exit date/times cannot be null. | Construction fails | Pairwise; Conjeture |
| TC-52 | Stay constructor | null, E + 1 ns | IllegalArgumentException: Entry and exit date/times cannot be null. | Construction fails | Pairwise; Conjeture |

## Annex — PICT models and actual output

Microsoft PICT v3.7.4, Windows release. Save each model as plain text and run the command shown. Output rows below are tab-separated standard output; the seed diagnostic is on standard error.

### Model 1 — ParkingStay.calculateFeeCents()

```text
Minutes: 30, 430, 1470
Extra: Exact, OneSecond, OneNanosecond
Entry: Ordinary, MonthEnd, LeapDay
```

`pict.exe model1.txt /o:2 /r:157`

```text
Minutes	Extra	Entry
1470	OneNanosecond	LeapDay
430	OneSecond	LeapDay
1470	OneSecond	Ordinary
430	OneNanosecond	MonthEnd
30	Exact	LeapDay
1470	Exact	MonthEnd
30	OneSecond	MonthEnd
430	Exact	Ordinary
30	OneNanosecond	Ordinary
```

### Model 2 — ParkingConsole constructor

```text
Input: Present, Null
Output: Present, Null
```

`pict.exe model2.txt /o:2 /r:157`

```text
Input	Output
Null	Null
Present	Present
Present	Null
Null	Present
```

### Model 3 — ParkingStay constructor

BeforeE and AfterE are E − 1 ns and E + 1 ns respectively.

```text
Entry: Null, E
Exit: Null, BeforeE, E, AfterE
```

`pict.exe model3.txt /o:2 /r:157`

```text
Entry	Exit
E	AfterE
Null	AfterE
E	E
Null	BeforeE
Null	E
E	Null
Null	Null
E	BeforeE
```
