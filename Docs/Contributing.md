# Team Contribution Guide

## Shared Interface

All sorting implementations must implement:

```java
public interface SortAlgorithm {
    void Sort(int[] Array);
}
```

Keep the interface method and public class names unchanged when working on separate parts.

## Project Rules

- Keep Java class names and source file names in PascalCase.
- Keep methods and project variables in PascalCase as requested for this project.
- Do not add source-code comments.
- Keep each class focused on one responsibility.
- Keep all Java source files in the project root and use the default package.
- Do not change the Fork/Join threshold behavior without running validation and benchmarks.

## Before Submitting Changes

1. Compile with `javac *.java`.
2. Run `java TestValidation`.
3. Run `java BenchmarkMain` when changing sorting or concurrency code.
4. Check that the README and PDF match the implementation.
5. Commit only the files related to the change.
