# brrPlayer · Glass experience and playback reliability

20 December 2026 · Documentation only. [Execution ledger](STATUS.md) · [Future GO](NEXT_AGENT_PROMPT.md) · [Mango Glass](https://github.com/Batmancpu/expmango/blob/main/docs/engine-implementation/README.md)

The owner prioritizes continuous seeking, a finished first screen, sustained scroll responsiveness, coherent material and useful local media information. Do not assume the old Round 5 checklist solves the newly observed defects. This plan supersedes conflicting choices about visible trailers, movie/year labels, duplicate donor motion and one final release. Preserve previously working commands, settings, signed updates and privacy. No light theme work.

Source baseline [Player 042d19d](https://github.com/Batmancpu/Player/tree/042d19d162a9173be82dfd362bdbe1f1d1cae0c4), [Round 5 closeout](../round-5/STATUS.md) records signed [1580](https://github.com/Batmancpu/Player/releases/tag/v0.1.1580) from 1e1a3a3. [Mango 422f361](https://github.com/Batmancpu/expmango/tree/422f36169518c22f1364cf350acd4f6d1c4d5fe9) and [Music 869add8](https://github.com/Batmancpu/brrMusic/tree/869add8bb411b605ddbe9c0a41460cae0b4b5689) are separate snapshots. Music is comparison-only. Recheck current heads and intervening releases at GO.

1. Read root AGENTS.md and mandatory context, existing CI, prior visual contracts and Round 3–5 closure records. Read Mango's plan and its linked guides. Application code stays here. All reusable motion and rendering live in Mango.
2. [Evidence](01-EVIDENCE.md) separates historical, current and reported issues. [Surfaces](02-SURFACES.md) and [interactions](03-INTERACTIONS.md) define design. [Engineering](04-ENGINEERING.md) specifies owners and integration.
3. [Ordered work](05-WORK.md) defines **seven delivery batches**. First improve playback and launch while building the independent demo. Then prove a real button-to-list transition before migrating everything else. [Verification](06-VERIFICATION.md) applies to every batch.
4. Exit each batch only after testing, visual inspection, correction and a verified signed ARM64 Player release with downloadable APK. Immediately continue. No mandatory user review. Each Mango E step is internal to that batch. No automatic publication of the engine under the retired identity.

Known unknowns include exact capture build and settings, seek latency by codec/storage, device GPU/thermal performance, specific portrait HTTP/decode failure and usable trademark assets. These require the experiments below. Do not wait on private media or substitute claims of exact Apple parity.
