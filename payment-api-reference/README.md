# Lab Bank Payment API (reference)

Fallback for Day 2 · Session 2

This is a finished Day 1 capstone: the Spec in `.kiro/specs/bill-payment/` and the
code that was built from it, one task at a time. Each task has one happy-path
test, nothing more. Use this folder for Day 2 Session 2 if your own capstone code
doesn't run. The Session 2 steps are the same (section "Day 2 Session 2" below), and
the spec files take the place of yours.

All data here is dummy.

## What's in the box

| Path | What it gives you |
|---|---|
| `.kiro/specs/bill-payment/` | The Day 1 capstone Spec: requirements.md (EARS), design.md, tasks.md |
| `docs/PRD.md` | The business brief: user stories, rules PR-1 to PR-9, acceptance criteria, sample data |
| `.kiro/steering/tech.md` | Stack and coding rules the agent must follow (BigDecimal, Clock, JdbcTemplate, errors) |
| `.kiro/steering/structure.md` | Packages, layers and naming |
| `docs/templates/test-cases.md` | The test case table for Day 2 Session 2 |
| `pom.xml` | Spring Boot 3.5, Java 17, SQLite, validation, JUnit 5, JaCoCo (80% gate on `verify`) |

## Run it

Needs JDK 17 and Maven 3.9 or newer installed on your computer. Check with `java -version` and `mvn -v`.

```bash
mvn test
mvn spring-boot:run
```

The app starts on http://localhost:8080 with the sample data from docs/PRD.md.

---

## Try it

```bash
mvn spring-boot:run

curl -s -X POST localhost:8080/api/payments/inquiry \
  -H 'Content-Type: application/json' -d '{"billNumber":"512345678901"}'

# take inquiryId from the answer above
curl -s -X POST localhost:8080/api/payments/pay \
  -H 'Content-Type: application/json' \
  -d '{"inquiryId":"<inquiryId>","sourceAccount":"1000000001"}'
```

To reset the data, stop the app and delete `labbank-payment.db`.

---

## Day 2 Session 2: test what you built (40 minutes)

You're in the reference copy, so the spec to read is `.kiro/specs/bill-payment/`.

You're done when `mvn verify` passes **and** every row in your
`docs/test-cases.md` maps to a test that would fail if someone broke that rule.

Run the gate first and watch it fail:

```bash
mvn verify
```

### 0. Install the two skills (5 minutes)

Two community Agent Skills do the heavy lifting in this session:

| Skill | From | What it does here |
|---|---|---|
| `qa-test-planner` | [softaworks/agent-toolkit](https://github.com/softaworks/agent-toolkit) | Writes QA test cases: ID, priority, preconditions, steps, expected result |
| `321-frameworks-spring-boot-testing-unit-tests` | [jabrena/plinth](https://github.com/jabrena/plinth) | Writes Spring Boot unit tests: Mockito, `@WebMvcTest` + `@MockitoBean`, `@ParameterizedTest`, fixed `Clock` |

Install them into this project, in the Kiro terminal:

```bash
npx skills add softaworks/agent-toolkit --skill qa-test-planner
npx skills add jabrena/plinth --skill 321-frameworks-spring-boot-testing-unit-tests
```

Pick **Kiro** and **project** scope when the installer asks. If it doesn't offer
Kiro, use **Agent Steering & Skills → + → agent skills (import)** in Kiro and
paste the GitHub URL of the skill's folder (not the repo root). Or copy each
skill folder into `.kiro/skills/<skill-name>/` yourself (the folder name must
match the skill name).

Open both `SKILL.md` files and read them, as you would any dependency. Then check
that Kiro sees them (Agent Steering & Skills panel, or type `/` in chat) and
commit:

```bash
git add .kiro/skills
git commit -m "Add QA and unit test skills"
```

### 1. QA test case document, no code yet

New chat (Default agent), so the capstone history doesn't fill the context:

> /qa-test-planner Write the test cases for the bill payment API.
> Rules: #docs/PRD.md (PR-1 to PR-9, AC-1 to AC-8)
> Spec: #requirements.md #design.md in .kiro/specs/
> Format: fill #docs/templates/test-cases.md, then one TC block per row.
> API only: skip UI, Figma and browsers. Every case gives the HTTP status,
> the errorCode and what must not happen. Level from design.md.
> Save as docs/test-cases.md. No test code yet.

The skill is set to run only when you call it by name, which is why the prompt
starts with `/qa-test-planner`. It brings the test case shape; the PRD brings the
numbers; your design.md brings the level and the error table.

Every TC block should answer: which rule (PR / AC / Req), priority, level,
Given (exact data), When, Then (exact values) and Must not happen.

### 1b. Review the document like a QA lead

> Check #docs/test-cases.md against the checklist at its end and #docs/PRD.md.
> Fill this matrix: rule × has a row, 3 edge rows, status + errorCode, must not.
> Mark the gaps. Don't edit yet.

Then: *Add rows for the gaps. Keep the IDs you have.*

Every number and every time limit needs three rows: balance one cent under,
exactly on, one cent over (PR-6); 14:59, 15:00 and 15:00 plus one second (PR-5);
Rp9.999.999,99, Rp10.000.000,00 and Rp10.000.000,01 (PR-7). Delete anything
about screens, browsers or Figma. Commit `docs/test-cases.md`: from here on it's
the answer key for the test prompt.

### 2. Unit tests, one prompt

In the Kiro chat (Default agent):

> /321-frameworks-spring-boot-testing-unit-tests
> Write the unit tests for the bill payment API.
> Cases: #docs/test-cases.md.
> One test per row, @DisplayName starts with the TC ID.
> - "Service unit" rows: PaymentServiceTest. Fixed Clock.
> - "Controller slice" rows: PaymentControllerTest, @WebMvcTest. Check the status,
>   field errors on 400, errorCode on 404/422.
>
> Then run mvn test.

### 3. Coverage gate

```bash
mvn verify
open target/site/jacoco/index.html
```

Read the red and yellow lines and ask for tests that cover them on purpose.

### 4. Break it on purpose

Change the balance check (PR-6) from `>=` to `>` (or `< 0` to `<= 0`, depending
on how your code is written). Run `mvn test`. A test must fail. If none does,
your suite is missing the "balance exactly equal" row. Put the code back.

### 5. Fix a failing run

If a test fails, don't let the agent change the test until it passes. Decide
first: is the test wrong, or is the code wrong? Check the rule in docs/PRD.md.

## What a good test looks like here

- It checks one behaviour, and its name says which one.
- It asserts the outcome: the total, the balance after, the exception and its
  `errorCode`, or what was saved. "No exception" alone isn't an assertion.
- On a failure case it checks that nothing was debited or saved
  (`verify(repo, never())`).
- It uses a fixed `Clock`, never the real time, so the 15-minute rule is exact.
- Coverage is the floor, not the goal.
