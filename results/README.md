# Results

Committed run output, one folder per repository:

```
<repo>/summary.json            whole-module headline scores (excluded classes left out) and metrics, per run kind
<repo>/targeted/<class>.json   one targeted run of one class
<repo>/targeted/kept/          the kept tests, at their paths in the repository
```

Each run file holds the setup it was measured on (the repository's and
MutaGate's commits; the Java, Maven, and PIT versions; the model and its
settings), the class's mutation score before and after, the acceptance rate,
attempts per kept test, the run ledger (one verdict per candidate test, with
its source), and every request to the model with its reply and the tokens it
used. Only tests that passed the gate are written to `kept/`.

Control runs go in `<repo>/control/` the same way. The summary reports each
run kind separately and, for classes run both ways, compares them.

Cascade runs, the local model first and Claude for what it left, go in
`<repo>/cascade/`, with the same layout and their own `summary.json`. Each
test and request there records which model wrote or answered it.
