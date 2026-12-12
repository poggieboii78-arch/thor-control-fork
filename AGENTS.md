## Continuous execution policy

When assigned a roadmap section or a batch of tasks:

- Maintain a checklist of outstanding tasks and update it as work progresses.
- Automatically proceed to the next actionable task after completing the current one.
- Do not end the turn merely because a fix was implemented, a discovery was made, or a test was inconclusive.
- If a task requires manual user testing, prepare it for testing, record the requirement, and continue working on other tasks.
- If a task becomes blocked, document the blocker and move on.
- Investigate alternative approaches rather than repeatedly performing identical inconclusive tests.
- Preserve existing functionality, hardware safety protections, and Android security protections.
- Perform all available automated and non-interactive validation.
- Keep the roadmap synchronized with actual implementation and validation status.
- Keep progress updates concise and avoid redundant investigations to conserve usage.
- Combine compatible fixes into a verified test build where practical.

### Stopping conditions

Only end the execution turn when:

- All actionable tasks within the assigned scope are completed.
- All remaining tasks genuinely require user intervention.
- Continuing would be unsafe.
- An actual execution or usage limit is reached.

Completing an individual task is not a stopping condition when other actionable tasks remain.

## Current assignment

Work through all outstanding fixes and compatibility items, in roadmap order. Prioritize reliability, fan noise, heat management, and stock feature parity.

Do not reimplement completed fixes unnecessarily. Use existing findings and builds as the starting point.

Once all actionable fixes are completed, prepare a combined test build and a concise manual testing checklist.
