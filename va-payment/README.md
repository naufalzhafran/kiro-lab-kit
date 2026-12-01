# Lab Bank VA Payments

Day 2 · Session 2: the security review lab

A small monorepo with a complete virtual account (VA) payment flow: a Spring
Boot API in `backend/` and an Angular app in `frontend/`. It works, it has
tests, and it has **security problems on purpose**. Your job in Session 2 is
to build a read-only `security-auditor` agent and let it find them, then prove
the findings.

All data is dummy. Never deploy this anywhere.

## The flow

```
Customer (Angular)                     API (Spring Boot)                Partner bank
─────────────────                      ─────────────────                ────────────
1. Sign in            ── POST /api/auth/login ──▶  token
2. Create a VA        ── POST /api/va ──────────▶  VA number, PENDING, 24 h
3. See how to pay     ── GET  /api/va/{va}/instructions ─▶ HTML
                                                                        4. Customer pays
                                         ◀── POST /api/callbacks/bank-payment ── (signed)
5. See it PAID        ── GET  /api/va ──────────▶  status PAID
   Ops team           ── GET  /api/admin/va/search?name= ─▶ VAs by owner
```

The **Bank simulator** page (`/bank`) plays the partner bank, so you can run
step 4 yourself.

| Screen | Route | Who |
|---|---|---|
| Sign in | `/login` | andi / andi123, budi / budi123, admin / admin123 |
| My VAs, New VA, VA detail | `/va`, `/va/new`, `/va/:vaNumber` | customers |
| Ops search | `/admin` | admin |
| Bank simulator | `/bank` | anyone (plays the bank) |

## Run it

Needs JDK 17, Maven 3.9+ and Node 22.22+ or 24.15+ (Angular 22).

```bash
# terminal 1
cd backend
mvn test
mvn spring-boot:run          # http://localhost:8080

# terminal 2
cd frontend
npm install
npm start                    # http://localhost:4200
```

To reset the data, stop the backend and delete `backend/labbank-va.db`.

## Session 2 practice

1. **Steering.** Add `.kiro/steering/security-compliance.md` with the bank's
   MUST / MUST NOT rules (slide "The rules").
2. **Skill.** Add `.kiro/skills/owasp-review/SKILL.md` (slide "The
   owasp-review skill").
3. **Agent.** Add `.kiro/agents/security-auditor.json`: tools `read` and
   `shell`, with only `git diff`, `git log`, `mvn dependency:tree` and
   `npm audit` allowed, no write (slide "The agent file").
4. **Test the fence.** In Kiro IDE, open a new chat and click the agent name
   (**Default**) in the chat input → security-auditor. Ask it to fix a file:
   it must refuse. Ask it to run `curl localhost:8080/actuator`: Kiro must ask
   you first. Click **Deny**.
5. **Review.** There is no diff yet, so name the scope:
   "Audit `backend/src/main` and `frontend/src/app` against OWASP Top 10:2025.
   Use the owasp-review skill." Save the result as `findings.json`.
6. **Triage.** Prove one High finding with a test or a curl call. Mark one
   finding as rejected, with the reason. Note both in `findings.json`.

You're done when `findings.json` has one finding marked proved and one marked
rejected, each with its reason.

## Hooks (slide "Agent Hooks")

`.kiro/hooks/backend-guard.json` has two hooks, both shipped with
`"enabled": false` so they don't get in the way of the fence test:

- **Block risky shell commands** (Pre Tool Use, `shell`): runs
  `scripts/check-cmd.sh`, which exits 1 on `curl`, `wget`, `git push` or
  `rm -rf`, so the command never runs.
- **Test after every write** (Post Tool Use, `write`): runs the backend tests
  after the agent writes a file, so a failing test goes back to the agent.

After step 4, set both to `"enabled": true`, switch back to the Default agent
and ask it to run `curl localhost:8080/actuator` again: this time the hook
blocks it before any prompt. The script needs a POSIX shell (on Windows, run
Kiro from Git Bash or WSL).

## Hints, if you're stuck

- Log in as budi and open one of andi's VAs.
- Put HTML or `${…}` in a VA note and open its page.
- Read `application.properties` and what `/actuator` shows.
- Send the bank callback twice, or without the `X-Signature` header.
