# Test cases: <feature>

Source: `.kiro/specs/<spec>/requirements.md` and `design.md` (and docs/PRD.md for the rule IDs). One row per case.

| ID | Requirement / Rule | Scenario | Input | Expected | Level | Test method |
|---|---|---|---|---|---|---|
| TC-01 | Req 2.3, PR-6 | Balance exactly equal to the total | balance 52500.00, total 52500.00 | Payment succeeds, balance after 0.00 | Service unit | |
| | | | | | | |

**Level** is one of: Service unit, Controller slice, Repository (see the Testing section of design.md).
Fill **Test method** once the test exists, so every row maps to one test.

## Checklist before you generate tests

- [ ] Every requirement in requirements.md and every PR rule has at least one row.
- [ ] Every number in a rule has three rows: just under, exactly on, just over.
- [ ] Every time limit has three rows too: one second before, exactly on, one second after.
- [ ] Every error in the design's error table has a row with its HTTP status and `errorCode`.
- [ ] Each failure case says what must *not* happen too (no debit, bill still UNPAID, no payment saved).
