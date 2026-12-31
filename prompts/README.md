# Prompts

| File | When | Goes to |
|---|---|---|
| 00-bootstrap | Once, after the project shell exists | Antigravity |
| 01-start-slice | Start of every slice | Antigravity |
| 02-resume-session | New chat or after a break | Antigravity |
| 03-finish-slice | End of every slice | Antigravity |
| 04-bug-or-regression | Something broke | Antigravity |
| 05-friction-fix | After daily use | Antigravity |
| 06-run-spike | Spikes S01 to S06 | Antigravity |
| 07-stuck-or-decision | A decision is needed | Antigravity |
| 08-polish-pass | Polish slices and before releases | Antigravity |
| 09-new-idea | An idea appears mid-slice | Antigravity |
| 10-explain | You want to understand something | Antigravity |
| claude-slice-review | After a slice (mandatory at checkpoints) | Claude |
| claude-decision-research | A decision needs research | Claude |
| claude-stuck | Antigravity cannot solve it | Claude |
| claude-plan-next-phase | Before big phases | Claude |

A prompt is text you paste. A skill (in `.agents/skills/`) is a saved procedure the agent loads itself; prompts simply tell the agent which skill to use.
