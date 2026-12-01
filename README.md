# Lab Kit

The hands-on projects for the two-day training. Each folder is its own project with its own README:
open that folder in Kiro IDE, not this root.

The Day 2 capstone (Agent Arena) is in its own repo.

All data here is dummy.

## What's in the kit

| Folder | When | What you do |
|---|---|---|
| [`payment-api/`](payment-api/) | Day 1 capstone, then Day 2 · Session 2 | Build a bill payment API with a Kiro Spec, then write its test suite |
| [`payment-api-reference/`](payment-api-reference/) | Day 2 · Session 2 (fallback) | A finished Day 1 capstone. Use it if your own code doesn't run |
| [`va-payment/`](va-payment/) | Day 2 · Session 2 | Security review lab: build a read-only `security-auditor` agent and prove its findings |

## Before you start

Install these and check them in a terminal:

| Tool | Version | Check |
|---|---|---|
| Kiro IDE | latest | open it and sign in |
| JDK | 17 | `java -version` |
| Maven | 3.9 or newer | `mvn -v` |
| Node.js | 22.22+ or 24.15+ (only for `va-payment/frontend`) | `node -v` |
| Git | any recent | `git --version` |

Then check that the first project builds:

```bash
cd payment-api
mvn test
```
