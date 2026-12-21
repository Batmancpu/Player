# Sanitized synthetic evidence

host-ratings-reference.json is a deterministic synthetic 10,000-title and 2,000,000-row workload. It compares a complete gzip scan against a streaming SQLite reference with 24 selected IDs. Thirty samples per condition, three alternating rounds. It contains no real titles or user data.

This is a host-language reference microbenchmark. It is not an Android app benchmark, emulator result, OPPO result, application peak-memory result, or release gate. The 2,424x median and 1,869x p95 scan/query ratios include Python implementations and host scheduling. Android results must come from the isolated instrumentation test and the real-device Macrobenchmark procedure.
